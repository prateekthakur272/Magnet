package io.github.prateekthakur272.magnet.engine.stream

import android.content.Context
import android.net.Uri
import android.os.Environment
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.prateekthakur272.magnet.data.local.db.dao.DownloadDao
import io.github.prateekthakur272.magnet.data.local.db.entity.DownloadEntity
import io.github.prateekthakur272.magnet.di.IoDispatcher
import io.github.prateekthakur272.magnet.domain.model.DownloadStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.nio.ByteBuffer
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Pure-Kotlin HLS (.m3u8) stream downloader with master-playlist selection
 * and optional AES-128 segment decryption.
 */
@Singleton
class HlsStreamEngine @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val okHttpClient: OkHttpClient,
    private val downloadDao: DownloadDao,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : StreamEngine {

    private companion object {
        const val PROGRESS_UPDATE_INTERVAL_MS = 400L
        const val PART_SUFFIX = ".magnet.part"
    }

    private data class AesKey(
        val keyBytes: ByteArray,
        val explicitIv: ByteArray?,
    )

    private data class Segment(
        val url: String,
        val sequence: Long,
        val key: AesKey?,
    )

    override suspend fun download(entity: DownloadEntity) = withContext(ioDispatcher) {
        try {
            downloadDao.updateStatus(entity.id, DownloadStatus.RESOLVING)

            val initialText = fetchText(entity.sourceUrl)
            val isDash = entity.sourceUrl.substringBefore('?').endsWith(".mpd", ignoreCase = true) ||
                initialText.contains("<MPD", ignoreCase = true)

            val segments = if (isDash) {
                val base = entity.sourceUrl.toHttpUrlOrNull()
                    ?: throw IllegalArgumentException("Invalid MPD URL")
                parseDashManifest(initialText, base)
            } else {
                val mediaPlaylistUrl = resolveMediaPlaylistUrl(entity.sourceUrl, initialText)
                val mediaBase = mediaPlaylistUrl.toHttpUrlOrNull()
                    ?: throw IllegalArgumentException("Invalid playlist URL")
                val mediaText = if (mediaPlaylistUrl == entity.sourceUrl) initialText else fetchText(mediaPlaylistUrl)
                parseMediaPlaylist(mediaText, mediaBase)
            }
            if (segments.isEmpty()) {
                throw IllegalStateException("No downloadable segments found in manifest")
            }

            val downloadsDir = resolveDownloadsDir()
            val desiredName = buildFileName(entity.fileName ?: entity.title)
            val safeName = resolveUniqueFileName(downloadsDir, desiredName)
            val targetFile = File(downloadsDir, safeName)
            val partFile = File(downloadsDir, "$safeName$PART_SUFFIX")

            downloadDao.updateMetadata(
                id = entity.id,
                fileName = safeName,
                mimeType = "video/mp2t",
                totalBytes = null,
                supportsRange = false,
                saveUri = Uri.fromFile(targetFile).toString(),
            )
            downloadDao.updateStatus(entity.id, DownloadStatus.DOWNLOADING)

            var downloadedBytes = 0L
            var lastReportTime = System.currentTimeMillis()
            var lastReportBytes = 0L

            partFile.outputStream().use { output ->
                segments.forEachIndexed { index, segment ->
                    val raw = fetchBytes(segment.url)
                    val data = if (segment.key != null) {
                        decryptAes128(raw, segment.key, segment.sequence)
                    } else {
                        raw
                    }
                    output.write(data)
                    downloadedBytes += data.size

                    val now = System.currentTimeMillis()
                    if (now - lastReportTime >= PROGRESS_UPDATE_INTERVAL_MS || index == segments.lastIndex) {
                        val elapsedSec = ((now - lastReportTime).coerceAtLeast(1L)) / 1000.0
                        val speed = ((downloadedBytes - lastReportBytes) / elapsedSec).toLong().coerceAtLeast(0L)
                        lastReportTime = now
                        lastReportBytes = downloadedBytes
                        val estimatedTotal = if (index + 1 > 0) {
                            (downloadedBytes / (index + 1)) * segments.size
                        } else {
                            null
                        }
                        downloadDao.updateProgress(
                            id = entity.id,
                            bytesDownloaded = downloadedBytes,
                            totalBytes = estimatedTotal,
                            speedBytesPerSec = speed,
                        )
                    }
                }
            }

            if (targetFile.exists()) targetFile.delete()
            if (!partFile.renameTo(targetFile)) {
                partFile.copyTo(targetFile, overwrite = true)
                partFile.delete()
            }

            val finalSize = targetFile.length()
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
            throw ce
        } catch (e: Exception) {
            downloadDao.updateStatus(
                id = entity.id,
                status = DownloadStatus.ERROR,
                errorMessage = e.message ?: "Stream download failed",
            )
        }
    }

    private fun resolveMediaPlaylistUrl(playlistUrl: String, text: String): String {
        if (!text.contains("#EXT-X-STREAM-INF")) return playlistUrl

        val base = playlistUrl.toHttpUrlOrNull() ?: return playlistUrl
        val lines = text.lines().map { it.trim() }
        var bestBandwidth = -1L
        var bestUrl: String? = null

        var i = 0
        while (i < lines.size) {
            val line = lines[i]
            if (line.startsWith("#EXT-X-STREAM-INF")) {
                val bandwidth = Regex("""BANDWIDTH=(\d+)""").find(line)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 0L
                val nextLine = lines.drop(i + 1).firstOrNull { it.isNotBlank() && !it.startsWith("#") }
                if (nextLine != null && bandwidth >= bestBandwidth) {
                    bestBandwidth = bandwidth
                    bestUrl = resolveUrl(base, nextLine)
                }
            }
            i++
        }
        return bestUrl ?: playlistUrl
    }

    private fun parseMediaPlaylist(text: String, base: HttpUrl): List<Segment> {
        val lines = text.lines().map { it.trim() }
        val segments = mutableListOf<Segment>()
        var sequence = 0L
        var currentKey: AesKey? = null
        val keyCache = mutableMapOf<String, ByteArray>()

        for (line in lines) {
            when {
                line.isBlank() -> continue
                line.startsWith("#EXT-X-MEDIA-SEQUENCE:") -> {
                    sequence = line.substringAfter(':').trim().toLongOrNull() ?: 0L
                }
                line.startsWith("#EXT-X-KEY:") -> {
                    if (line.contains("METHOD=AES-128", ignoreCase = true)) {
                        val keyUri = Regex("""URI="([^"]+)"""").find(line)?.groupValues?.getOrNull(1)
                        if (keyUri != null) {
                            val resolvedKeyUrl = resolveUrl(base, keyUri)
                            val keyBytes = keyCache.getOrPut(resolvedKeyUrl) { fetchBytes(resolvedKeyUrl) }
                            val ivHex = Regex("""IV=0[xX]([0-9a-fA-F]+)""").find(line)?.groupValues?.getOrNull(1)
                            val ivBytes = ivHex?.let { hexToBytes(it) }
                            currentKey = AesKey(keyBytes = keyBytes, explicitIv = ivBytes)
                        }
                    } else if (line.contains("METHOD=NONE", ignoreCase = true)) {
                        currentKey = null
                    }
                }
                line.startsWith("#") -> continue
                else -> {
                    segments.add(
                        Segment(
                            url = resolveUrl(base, line),
                            sequence = sequence++,
                            key = currentKey,
                        ),
                    )
                }
            }
        }
        return segments
    }

    private fun parseDashManifest(xml: String, base: HttpUrl): List<Segment> {
        if (xml.contains("<ContentProtection", ignoreCase = true)) {
            throw IllegalStateException("DRM-protected DASH streams cannot be downloaded")
        }
        val baseUrl = Regex("""<BaseURL[^>]*>([^<]+)</BaseURL>""", RegexOption.IGNORE_CASE)
            .find(xml)?.groupValues?.getOrNull(1)?.trim()
        val segmentBase = baseUrl?.let { resolveUrl(base, it).toHttpUrlOrNull() } ?: base

        val mediaUrls = Regex("""<SegmentURL[^>]*media="([^"]+)"""", RegexOption.IGNORE_CASE)
            .findAll(xml)
            .map { resolveUrl(segmentBase, it.groupValues[1]) }
            .toList()

        if (mediaUrls.isNotEmpty()) {
            return mediaUrls.mapIndexed { idx, url ->
                Segment(url = url, sequence = idx.toLong(), key = null)
            }
        }

        // Expand <SegmentTemplate media="..." initialization="..." startNumber="..."><SegmentTimeline>
        val templateMatch = Regex("""<SegmentTemplate[^>]+>""", RegexOption.IGNORE_CASE).find(xml)
        if (templateMatch != null) {
            val tag = templateMatch.value
            val mediaTemplate = Regex("""media="([^"]+)"""").find(tag)?.groupValues?.getOrNull(1)
            val initTemplate = Regex("""initialization="([^"]+)"""").find(tag)?.groupValues?.getOrNull(1)
            val startNumber = Regex("""startNumber="(\d+)"""").find(tag)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 1L
            if (mediaTemplate != null) {
                val result = mutableListOf<Segment>()
                var seq = 0L
                if (initTemplate != null) {
                    result.add(Segment(url = resolveUrl(segmentBase, initTemplate), sequence = seq++, key = null))
                }
                val timelineEntries = Regex("""<S[^>]+/>""", RegexOption.IGNORE_CASE).findAll(xml).toList()
                if (timelineEntries.isNotEmpty()) {
                    var time = 0L
                    var number = startNumber
                    for (entry in timelineEntries) {
                        val sTag = entry.value
                        val explicitT = Regex("""\bt="(\d+)"""").find(sTag)?.groupValues?.getOrNull(1)?.toLongOrNull()
                        if (explicitT != null) time = explicitT
                        val d = Regex("""\bd="(\d+)"""").find(sTag)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: continue
                        val repeat = Regex("""\br="(-?\d+)"""").find(sTag)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
                        val count = if (repeat >= 0) repeat + 1 else 1
                        repeat(count) {
                            val expanded = mediaTemplate
                                .replace("\$Number\$", number.toString())
                                .replace("\$Time\$", time.toString())
                            result.add(Segment(url = resolveUrl(segmentBase, expanded), sequence = seq++, key = null))
                            time += d
                            number++
                        }
                    }
                    return result
                }
            }
        }

        // Fallback: single-file BaseURL DASH stream
        if (baseUrl != null) {
            return listOf(Segment(url = resolveUrl(base, baseUrl), sequence = 0L, key = null))
        }
        return emptyList()
    }

    private fun decryptAes128(data: ByteArray, key: AesKey, sequence: Long): ByteArray {
        val iv = key.explicitIv ?: ByteBuffer.allocate(16).putLong(8, sequence).array()
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key.keyBytes, "AES"), IvParameterSpec(iv))
        return cipher.doFinal(data)
    }

    private fun hexToBytes(hex: String): ByteArray {
        val padded = hex.padStart(32, '0').takeLast(32)
        return ByteArray(16) { index ->
            padded.substring(index * 2, index * 2 + 2).toInt(16).toByte()
        }
    }

    private fun resolveUrl(base: HttpUrl, reference: String): String =
        base.resolve(reference)?.toString() ?: reference

    private fun fetchText(url: String): String {
        val request = Request.Builder().url(url).get().build()
        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code} for $url")
            return response.body?.string() ?: throw IllegalStateException("Empty response")
        }
    }

    private fun fetchBytes(url: String): ByteArray {
        val request = Request.Builder().url(url).get().build()
        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code} for segment")
            return response.body?.bytes() ?: throw IllegalStateException("Empty segment body")
        }
    }

    private fun buildFileName(raw: String): String {
        val cleaned = raw.replace(Regex("""[\\/:*?"<>|]"""), "_").trim()
            .ifBlank { "stream_${System.currentTimeMillis()}" }
        return if (cleaned.endsWith(".ts", ignoreCase = true)) {
            cleaned
        } else {
            "${cleaned.substringBeforeLast('.').ifBlank { cleaned }}.ts"
        }
    }

    private fun resolveUniqueFileName(dir: File, desired: String): String {
        if (!File(dir, desired).exists() && !File(dir, "$desired$PART_SUFFIX").exists()) {
            return desired
        }
        val base = desired.substringBeforeLast('.')
        val ext = ".${desired.substringAfterLast('.')}"
        var counter = 1
        while (counter < 10_000) {
            val candidate = "$base ($counter)$ext"
            if (!File(dir, candidate).exists() && !File(dir, "$candidate$PART_SUFFIX").exists()) {
                return candidate
            }
            counter++
        }
        return "${base}_${System.currentTimeMillis()}$ext"
    }

    private fun resolveDownloadsDir(): File {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: File(context.filesDir, "downloads")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }
}
