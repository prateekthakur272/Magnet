package io.github.prateekthakur272.magnet.engine.torrent

import android.content.Context
import android.net.Uri
import android.os.Environment
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.prateekthakur272.magnet.data.local.db.dao.DownloadDao
import io.github.prateekthakur272.magnet.data.local.db.entity.DownloadEntity
import io.github.prateekthakur272.magnet.di.IoDispatcher
import io.github.prateekthakur272.magnet.domain.model.DownloadStatus
import io.github.prateekthakur272.magnet.domain.repository.SettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.libtorrent4j.SessionManager
import org.libtorrent4j.Sha1Hash
import org.libtorrent4j.TorrentInfo
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LibtorrentEngine @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val okHttpClient: OkHttpClient,
    private val downloadDao: DownloadDao,
    private val settingsRepository: SettingsRepository,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : TorrentEngine {

    private companion object {
        const val POLL_INTERVAL_MS = 1_000L
        const val METADATA_TIMEOUT_SEC = 60L
    }

    private val sessionLock = Any()
    private var sessionManager: SessionManager? = null
    private val activeHashes = ConcurrentHashMap<String, Sha1Hash>()

    private fun getOrStartSession(): SessionManager = synchronized(sessionLock) {
        sessionManager?.let { existing ->
            if (!existing.isRunning) existing.start()
            return existing
        }
        SessionManager().apply {
            start()
            sessionManager = this
        }
    }

    override suspend fun download(entity: DownloadEntity) = withContext(ioDispatcher) {
        var torrentInfo: TorrentInfo? = null
        try {
            downloadDao.updateStatus(entity.id, DownloadStatus.RESOLVING)

            val session = getOrStartSession()
            val saveDir = resolveSaveDir()
            val source = entity.sourceUrl.trim()

            torrentInfo = when {
                source.startsWith("magnet:", ignoreCase = true) -> {
                    val data = session.fetchMagnet(source, METADATA_TIMEOUT_SEC.toInt(), saveDir)
                        ?: throw IllegalStateException("Timed out fetching magnet metadata")
                    TorrentInfo.bdecode(data)
                }
                source.startsWith("http://", ignoreCase = true) ||
                    source.startsWith("https://", ignoreCase = true) -> {
                    val bytes = downloadTorrentFileBytes(source)
                    TorrentInfo.bdecode(bytes)
                }
                source.startsWith("content://", ignoreCase = true) ||
                    source.startsWith("file://", ignoreCase = true) -> {
                    val cachedFile = cacheTorrentFile(entity.id, Uri.parse(source))
                    val bytes = cachedFile.readBytes()
                    TorrentInfo.bdecode(bytes)
                }
                else -> throw IllegalArgumentException("Unsupported torrent source")
            }

            val info = torrentInfo
            val resolvedName = info.name().ifBlank { entity.title }
            val totalBytes = info.totalSize().takeIf { it > 0L }
            val targetPath = File(saveDir, resolvedName)

            downloadDao.updateMetadata(
                id = entity.id,
                fileName = resolvedName,
                mimeType = "application/x-bittorrent",
                totalBytes = totalBytes,
                supportsRange = false,
                saveUri = Uri.fromFile(targetPath).toString(),
            )
            downloadDao.updateStatus(entity.id, DownloadStatus.DOWNLOADING)

            session.download(info, saveDir)

            val infoHash = info.infoHash()
            activeHashes[entity.id] = infoHash
            while (true) {
                delay(POLL_INTERVAL_MS)
                val handle = session.find(infoHash) ?: break
                val status = handle.status()
                val doneBytes = status.totalDone().coerceAtLeast(0L)
                val speed = status.downloadRate().toLong().coerceAtLeast(0L)

                downloadDao.updateProgress(
                    id = entity.id,
                    bytesDownloaded = doneBytes,
                    totalBytes = totalBytes,
                    speedBytesPerSec = speed,
                )

                if (status.isFinished || status.isSeeding) {
                    downloadDao.updateProgress(
                        id = entity.id,
                        bytesDownloaded = totalBytes ?: doneBytes,
                        totalBytes = totalBytes ?: doneBytes,
                        speedBytesPerSec = 0L,
                    )
                    downloadDao.updateStatus(
                        id = entity.id,
                        status = DownloadStatus.COMPLETED,
                        completedAtEpochMs = System.currentTimeMillis(),
                    )
                    val shouldSeed = settingsRepository.observeSettings().first().seedAfterComplete
                    if (!shouldSeed) {
                        handle.pause()
                    }
                    break
                }
            }
        } catch (ce: CancellationException) {
            torrentInfo?.let { info ->
                runCatching { getOrStartSession().find(info.infoHash())?.pause() }
            }
            throw ce
        } catch (e: Exception) {
            downloadDao.updateStatus(
                id = entity.id,
                status = DownloadStatus.ERROR,
                errorMessage = e.message ?: "Torrent download failed",
            )
        } finally {
            activeHashes.remove(entity.id)
        }
    }

    override fun remove(downloadId: String, deleteFiles: Boolean) {
        val cached = File(File(context.filesDir, "torrents"), "$downloadId.torrent")
        runCatching { if (cached.exists()) cached.delete() }
        val hash = activeHashes.remove(downloadId) ?: return
        runCatching {
            val session = synchronized(sessionLock) { sessionManager } ?: return
            val handle = session.find(hash) ?: return
            session.remove(handle)
        }
    }

    private fun downloadTorrentFileBytes(url: String): ByteArray {
        val request = Request.Builder().url(url).get().build()
        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("Failed to fetch .torrent (HTTP ${response.code})")
            }
            return response.body?.bytes() ?: throw IllegalStateException("Empty .torrent body")
        }
    }

    private fun cacheTorrentFile(downloadId: String, uri: Uri): File {
        val cacheDir = File(context.filesDir, "torrents").apply { if (!exists()) mkdirs() }
        val cached = File(cacheDir, "$downloadId.torrent")
        if (cached.exists() && cached.length() > 0L) return cached
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Could not open torrent file")
        cached.writeBytes(bytes)
        return cached
    }

    private fun resolveSaveDir(): File {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: File(context.filesDir, "downloads")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }
}
