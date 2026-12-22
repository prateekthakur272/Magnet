package io.github.prateekthakur272.magnet.engine.video

import android.content.Context
import android.net.Uri
import android.os.Environment
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.prateekthakur272.magnet.data.local.db.dao.DownloadDao
import io.github.prateekthakur272.magnet.data.local.db.entity.DownloadEntity
import io.github.prateekthakur272.magnet.di.IoDispatcher
import io.github.prateekthakur272.magnet.domain.model.DownloadStatus
import io.github.prateekthakur272.magnet.domain.model.VideoFormatOption
import io.github.prateekthakur272.magnet.domain.repository.SettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class YtDlpVideoEngine @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val downloadDao: DownloadDao,
    private val settingsRepository: SettingsRepository,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : VideoSiteEngine {

    private companion object {
        const val PROGRESS_UPDATE_INTERVAL_MS = 500L
        const val YOUTUBE_EXTRACTOR_ARGS = "youtube:player_client=default,-tv_samsung"
    }

    private val initialized = AtomicBoolean(false)
    private val updateAttempted = AtomicBoolean(false)

    private fun ensureInitialized() {
        val ytDlp = YoutubeDL.getInstance()
        if (initialized.compareAndSet(false, true)) {
            runCatching {
                ytDlp.init(context)
            }.onFailure { error ->
                initialized.set(false)
                throw error
            }
        }
        // Best-effort update of the bundled yt-dlp binary once per app process so YouTube extractors stay current.
        if (updateAttempted.compareAndSet(false, true)) {
            runCatching {
                ytDlp.updateYoutubeDL(context, YoutubeDL.UpdateChannel.STABLE)
            }
        }
    }

    override suspend fun download(entity: DownloadEntity) = withContext(ioDispatcher) {
        val processId = "magnet_${entity.id}"
        try {
            downloadDao.updateStatus(entity.id, DownloadStatus.RESOLVING)
            ensureInitialized()

            val downloadsDir = resolveDownloadsDir()
            val ytDlp = YoutubeDL.getInstance()
            val selectedFormat = entity.videoFormat ?: settingsRepository.observeSettings().first().videoFormat

            val infoRequest = YoutubeDLRequest(entity.sourceUrl).apply {
                addOption("--no-warnings")
                addOption("--no-playlist")
                addOption("--extractor-args", YOUTUBE_EXTRACTOR_ARGS)
            }
            val info = runCatching { ytDlp.getInfo(infoRequest) }.getOrNull()

            val title = info?.title?.takeIf { it.isNotBlank() } ?: entity.title
            val safeName = title.replace(Regex("""[\\/:*?"<>|]"""), "_").trim()
                .ifBlank { "video_${System.currentTimeMillis()}" }
            val ext = if (selectedFormat == VideoFormatOption.AUDIO_M4A) {
                "m4a"
            } else {
                info?.ext?.takeIf { it.isNotBlank() } ?: "mp4"
            }
            val outputTemplate = File(downloadsDir, "$safeName.%(ext)s").absolutePath
            val expectedFile = File(downloadsDir, "$safeName.$ext")
            val totalBytes = info?.fileSize?.takeIf { it > 0L }

            downloadDao.updateMetadata(
                id = entity.id,
                fileName = "$safeName.$ext",
                mimeType = if (selectedFormat == VideoFormatOption.AUDIO_M4A) "audio/mp4" else "video/$ext",
                totalBytes = totalBytes,
                supportsRange = false,
                saveUri = Uri.fromFile(expectedFile).toString(),
            )
            downloadDao.updateStatus(entity.id, DownloadStatus.DOWNLOADING)

            val formatCandidates = buildList {
                add(selectedFormat.ytDlpFormat)
                add("b[ext=mp4]/b/18/worst[ext=mp4]/worst")
                add(null) // Let yt-dlp pick any single-file format available without ffmpeg
            }.distinct()

            var lastError: Exception? = null
            var succeeded = false
            for (format in formatCandidates) {
                val request = YoutubeDLRequest(entity.sourceUrl).apply {
                    addOption("--no-warnings")
                    addOption("--no-playlist")
                    addOption("--no-mtime")
                    addOption("--extractor-args", YOUTUBE_EXTRACTOR_ARGS)
                    if (format != null) {
                        addOption("-f", format)
                    }
                    addOption("-o", outputTemplate)
                }

                val lastReportMs = AtomicLong(0L)
                val progressScope = CoroutineScope(ioDispatcher)
                try {
                    ytDlp.execute(request, processId) { progress, _, line ->
                        val now = System.currentTimeMillis()
                        val prev = lastReportMs.get()
                        if (now - prev >= PROGRESS_UPDATE_INTERVAL_MS && lastReportMs.compareAndSet(prev, now)) {
                            val estimatedDownloaded = if (totalBytes != null && progress >= 0f) {
                                ((totalBytes * progress) / 100f).toLong().coerceIn(0L, totalBytes)
                            } else {
                                0L
                            }
                            val speed = YtDlpSpeedParser.parseBytesPerSec(line)
                            progressScope.launch {
                                downloadDao.updateProgress(
                                    id = entity.id,
                                    bytesDownloaded = estimatedDownloaded,
                                    totalBytes = totalBytes,
                                    speedBytesPerSec = speed,
                                )
                            }
                        }
                    }
                    succeeded = true
                    break
                } catch (ce: CancellationException) {
                    throw ce
                } catch (e: Exception) {
                    lastError = e
                    val msg = e.message.orEmpty()
                    if (!msg.contains("Requested format is not available", ignoreCase = true)) {
                        throw e
                    }
                }
            }
            if (!succeeded) {
                throw lastError ?: IllegalStateException("No playable format available for this video")
            }

            val finalFile = expectedFile.takeIf { it.exists() }
                ?: downloadsDir.listFiles()
                    ?.filter { it.isFile && it.name.startsWith(safeName) }
                    ?.maxByOrNull { it.lastModified() }
            val finalSize = finalFile?.length() ?: totalBytes ?: 0L
            if (finalFile != null && finalFile.absolutePath != expectedFile.absolutePath) {
                downloadDao.updateMetadata(
                    id = entity.id,
                    fileName = finalFile.name,
                    mimeType = if (selectedFormat == VideoFormatOption.AUDIO_M4A) "audio/mp4" else "video/${finalFile.extension.ifBlank { "mp4" }}",
                    totalBytes = finalSize,
                    supportsRange = false,
                    saveUri = Uri.fromFile(finalFile).toString(),
                )
            }
            downloadDao.updateProgress(
                id = entity.id,
                bytesDownloaded = finalSize,
                totalBytes = finalSize,
                speedBytesPerSec = 0L,
            )
            downloadDao.updateStatus(
                id = entity.id,
                status = DownloadStatus.COMPLETED,
                completedAtEpochMs = System.currentTimeMillis(),
            )
        } catch (ce: CancellationException) {
            runCatching { YoutubeDL.getInstance().destroyProcessById(processId) }
            throw ce
        } catch (e: Exception) {
            downloadDao.updateStatus(
                id = entity.id,
                status = DownloadStatus.ERROR,
                errorMessage = formatErrorMessage(e.message),
            )
        }
    }

    private fun formatErrorMessage(raw: String?): String {
        if (raw.isNullOrBlank()) return "Video extraction failed"
        val errorLines = raw.lineSequence()
            .map { it.trim() }
            .filter { it.startsWith("ERROR:", ignoreCase = true) }
            .toList()
        return if (errorLines.isNotEmpty()) {
            errorLines.joinToString("\n").removePrefix("ERROR:").trim()
        } else {
            raw.trim()
        }
    }

    private fun resolveDownloadsDir(): File {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: File(context.filesDir, "downloads")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }
}
