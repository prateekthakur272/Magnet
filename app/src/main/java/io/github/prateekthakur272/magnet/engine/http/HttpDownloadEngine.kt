package io.github.prateekthakur272.magnet.engine.http

import android.content.Context
import android.net.Uri
import android.os.Environment
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.prateekthakur272.magnet.data.local.db.dao.DownloadDao
import io.github.prateekthakur272.magnet.data.local.db.entity.DownloadEntity
import io.github.prateekthakur272.magnet.data.local.db.entity.DownloadSegmentEntity
import io.github.prateekthakur272.magnet.di.IoDispatcher
import io.github.prateekthakur272.magnet.domain.model.DownloadStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.net.URLDecoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HttpDownloadEngine @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val okHttpClient: OkHttpClient,
    private val downloadDao: DownloadDao,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    private companion object {
        const val MIN_SEGMENTED_SIZE_BYTES = 2L * 1024L * 1024L // 2 MB
        const val DEFAULT_SEGMENT_COUNT = 4
        const val BUFFER_SIZE = 32 * 1024
        const val PROGRESS_UPDATE_INTERVAL_MS = 400L
        const val PART_SUFFIX = ".magnet.part"
        const val MAX_TRANSIENT_RETRIES = 3
        const val INITIAL_RETRY_DELAY_MS = 1_000L
    }

    private data class ProbeResult(
        val fileName: String,
        val mimeType: String?,
        val totalBytes: Long?,
        val supportsRange: Boolean,
    )

    suspend fun download(entity: DownloadEntity) = withContext(ioDispatcher) {
        try {
            downloadDao.updateStatus(entity.id, DownloadStatus.RESOLVING)

            val probe = probe(entity.sourceUrl, entity.fileName ?: entity.title)
            val downloadsDir = resolveDownloadsDir()
            val safeFileName = if (!entity.fileName.isNullOrBlank()) {
                sanitizeFileName(entity.fileName)
            } else {
                resolveUniqueFileName(downloadsDir, sanitizeFileName(probe.fileName))
            }
            val targetFile = File(downloadsDir, safeFileName)
            val partFile = File(downloadsDir, "$safeFileName$PART_SUFFIX")

            downloadDao.updateMetadata(
                id = entity.id,
                fileName = safeFileName,
                mimeType = probe.mimeType,
                totalBytes = probe.totalBytes,
                supportsRange = probe.supportsRange,
                saveUri = Uri.fromFile(targetFile).toString(),
            )

            downloadDao.updateStatus(entity.id, DownloadStatus.DOWNLOADING)

            val shouldSegment = probe.supportsRange &&
                probe.totalBytes != null &&
                probe.totalBytes >= MIN_SEGMENTED_SIZE_BYTES

            var attempt = entity.retryCount
            while (true) {
                try {
                    if (shouldSegment) {
                        downloadSegmented(
                            id = entity.id,
                            url = entity.sourceUrl,
                            partFile = partFile,
                            totalBytes = probe.totalBytes,
                        )
                    } else {
                        downloadSingle(
                            id = entity.id,
                            url = entity.sourceUrl,
                            partFile = partFile,
                            totalBytes = probe.totalBytes,
                            supportsRange = probe.supportsRange,
                        )
                    }
                    break
                } catch (ce: CancellationException) {
                    throw ce
                } catch (ioe: IOException) {
                    if (attempt >= MAX_TRANSIENT_RETRIES) throw ioe
                    attempt++
                    downloadDao.updateRetryCount(entity.id, attempt)
                    delay(INITIAL_RETRY_DELAY_MS * (1L shl (attempt - 1)))
                }
            }

            if (targetFile.exists()) targetFile.delete()
            if (!partFile.renameTo(targetFile)) {
                partFile.copyTo(targetFile, overwrite = true)
                partFile.delete()
            }

            downloadDao.deleteSegments(entity.id)
            downloadDao.updateRetryCount(entity.id, 0)
            downloadDao.updateProgress(
                id = entity.id,
                bytesDownloaded = targetFile.length(),
                totalBytes = targetFile.length(),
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
                errorMessage = e.message ?: "Download failed",
            )
        }
    }

    private fun resolveDownloadsDir(): File {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: File(context.filesDir, "downloads")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun probe(url: String, fallbackName: String): ProbeResult {
        val headRequest = Request.Builder().url(url).head().build()
        runCatching {
            okHttpClient.newCall(headRequest).execute().use { response ->
                if (response.isSuccessful) {
                    return extractProbeResult(url, fallbackName, response)
                }
            }
        }

        // Fallback: GET first byte for servers that reject HEAD
        val rangeRequest = Request.Builder()
            .url(url)
            .header("Range", "bytes=0-0")
            .get()
            .build()
        okHttpClient.newCall(rangeRequest).execute().use { response ->
            val contentRange = response.header("Content-Range")
            val totalFromRange = contentRange?.substringAfter('/')?.toLongOrNull()
            val supportsRange = response.code == 206 ||
                response.header("Accept-Ranges").equals("bytes", ignoreCase = true)
            val base = extractProbeResult(url, fallbackName, response)
            return base.copy(
                totalBytes = totalFromRange ?: base.totalBytes,
                supportsRange = supportsRange,
            )
        }
    }

    private fun extractProbeResult(
        url: String,
        fallbackName: String,
        response: Response,
    ): ProbeResult {
        val disposition = response.header("Content-Disposition")
        val fileName = parseContentDispositionFilename(disposition)
            ?: url.substringAfterLast('/').substringBefore('?').substringBefore('#')
                .takeIf { it.isNotBlank() }
            ?: fallbackName
        val mimeType = response.header("Content-Type")?.substringBefore(';')?.trim()
        val contentLength = response.header("Content-Length")?.toLongOrNull()?.takeIf { it > 0L }
        val supportsRange = response.header("Accept-Ranges").equals("bytes", ignoreCase = true)
        return ProbeResult(
            fileName = fileName,
            mimeType = mimeType,
            totalBytes = contentLength,
            supportsRange = supportsRange,
        )
    }

    private suspend fun downloadSegmented(
        id: String,
        url: String,
        partFile: File,
        totalBytes: Long,
    ) = coroutineScope {
        val existing = downloadDao.getSegments(id)
        val segments = if (existing.isNotEmpty() && existing.last().endByte == totalBytes - 1) {
            existing
        } else {
            downloadDao.deleteSegments(id)
            createSegments(id, totalBytes, DEFAULT_SEGMENT_COUNT).also {
                downloadDao.upsertSegments(it)
            }
        }

        // Pre-allocate file length for concurrent random-access writes
        RandomAccessFile(partFile, "rw").use { raf ->
            if (raf.length() != totalBytes) {
                raf.setLength(totalBytes)
            }
        }

        val segmentBytes = ConcurrentHashMap<Int, Long>()
        segments.forEach { segmentBytes[it.segmentIndex] = it.downloadedBytes }

        val totalDownloaded = AtomicLong(segments.sumOf { it.downloadedBytes })
        val lastReportTime = AtomicLong(System.currentTimeMillis())
        val lastReportBytes = AtomicLong(totalDownloaded.get())

        val jobs = segments.filterNot { it.completed }.map { segment ->
            async(ioDispatcher) {
                var downloaded = segment.downloadedBytes
                val rangeStart = segment.startByte + downloaded
                if (rangeStart > segment.endByte) {
                    downloadDao.updateSegmentProgress(id, segment.segmentIndex, downloaded, true)
                    return@async
                }

                val request = Request.Builder()
                    .url(url)
                    .header("Range", "bytes=$rangeStart-${segment.endByte}")
                    .build()

                okHttpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful && response.code != 206) {
                        throw IllegalStateException("HTTP ${response.code} for segment ${segment.segmentIndex}")
                    }
                    val body = response.body ?: throw IllegalStateException("Empty response body")
                    body.byteStream().use { input ->
                        RandomAccessFile(partFile, "rw").use { raf ->
                            raf.seek(rangeStart)
                            val buffer = ByteArray(BUFFER_SIZE)
                            while (true) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                raf.write(buffer, 0, read)
                                downloaded += read
                                segmentBytes[segment.segmentIndex] = downloaded
                                val currentTotal = totalDownloaded.addAndGet(read.toLong())

                                val now = System.currentTimeMillis()
                                val prevTime = lastReportTime.get()
                                if (now - prevTime >= PROGRESS_UPDATE_INTERVAL_MS &&
                                    lastReportTime.compareAndSet(prevTime, now)
                                ) {
                                    val prevBytes = lastReportBytes.getAndSet(currentTotal)
                                    val elapsedSec = ((now - prevTime).coerceAtLeast(1L)) / 1000.0
                                    val speed = ((currentTotal - prevBytes) / elapsedSec).toLong().coerceAtLeast(0L)
                                    downloadDao.updateSegmentProgress(id, segment.segmentIndex, downloaded, false)
                                    downloadDao.updateProgress(id, currentTotal, totalBytes, speed)
                                }
                            }
                        }
                    }
                }
                downloadDao.updateSegmentProgress(id, segment.segmentIndex, downloaded, true)
            }
        }
        jobs.awaitAll()
    }

    private suspend fun downloadSingle(
        id: String,
        url: String,
        partFile: File,
        totalBytes: Long?,
        supportsRange: Boolean,
    ) {
        val existingBytes = if (supportsRange && partFile.exists()) partFile.length() else 0L
        val requestBuilder = Request.Builder().url(url)
        if (existingBytes > 0L) {
            requestBuilder.header("Range", "bytes=$existingBytes-")
        }

        var downloaded = existingBytes
        var lastReportTime = System.currentTimeMillis()
        var lastReportBytes = existingBytes

        okHttpClient.newCall(requestBuilder.build()).execute().use { response ->
            if (!response.isSuccessful && response.code != 206) {
                throw IllegalStateException("HTTP ${response.code}")
            }
            val append = response.code == 206 && existingBytes > 0L
            if (!append) {
                downloaded = 0L
                lastReportBytes = 0L
            }
            val body = response.body ?: throw IllegalStateException("Empty response body")
            val resolvedTotal = totalBytes ?: body.contentLength().takeIf { it > 0L }?.let {
                if (append) it + existingBytes else it
            }

            body.byteStream().use { input ->
                java.io.FileOutputStream(partFile, append).use { output ->
                    val buffer = ByteArray(BUFFER_SIZE)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read

                        val now = System.currentTimeMillis()
                        if (now - lastReportTime >= PROGRESS_UPDATE_INTERVAL_MS) {
                            val elapsedSec = ((now - lastReportTime).coerceAtLeast(1L)) / 1000.0
                            val speed = ((downloaded - lastReportBytes) / elapsedSec).toLong().coerceAtLeast(0L)
                            lastReportTime = now
                            lastReportBytes = downloaded
                            downloadDao.updateProgress(id, downloaded, resolvedTotal, speed)
                        }
                    }
                }
            }
        }
    }

    private fun createSegments(
        downloadId: String,
        totalBytes: Long,
        count: Int,
    ): List<DownloadSegmentEntity> {
        val chunkSize = totalBytes / count
        return (0 until count).map { index ->
            val start = index * chunkSize
            val end = if (index == count - 1) totalBytes - 1 else (start + chunkSize - 1)
            DownloadSegmentEntity(
                downloadId = downloadId,
                segmentIndex = index,
                startByte = start,
                endByte = end,
            )
        }
    }

    private fun parseContentDispositionFilename(header: String?): String? {
        if (header.isNullOrBlank()) return null
        val utf8Match = Regex("""filename\*=UTF-8''([^;\r\n]+)""", RegexOption.IGNORE_CASE)
            .find(header)?.groupValues?.getOrNull(1)
        if (!utf8Match.isNullOrBlank()) {
            return runCatching { URLDecoder.decode(utf8Match, "UTF-8") }.getOrDefault(utf8Match)
        }
        val plainMatch = Regex("""filename="?([^";\r\n]+)"?""", RegexOption.IGNORE_CASE)
            .find(header)?.groupValues?.getOrNull(1)
        return plainMatch?.trim()?.takeIf { it.isNotBlank() }
    }

    private fun sanitizeFileName(raw: String): String {
        val cleaned = raw.replace(Regex("""[\\/:*?"<>|]"""), "_").trim()
        return cleaned.ifBlank { "download_${System.currentTimeMillis()}" }
    }

    private fun resolveUniqueFileName(dir: File, desired: String): String {
        if (!File(dir, desired).exists() && !File(dir, "$desired$PART_SUFFIX").exists()) {
            return desired
        }
        val dotIndex = desired.lastIndexOf('.')
        val base = if (dotIndex > 0) desired.substring(0, dotIndex) else desired
        val ext = if (dotIndex > 0) desired.substring(dotIndex) else ""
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
}
