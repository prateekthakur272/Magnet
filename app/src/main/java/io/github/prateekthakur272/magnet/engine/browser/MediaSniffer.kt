package io.github.prateekthakur272.magnet.engine.browser

import android.net.Uri
import io.github.prateekthakur272.magnet.domain.model.DetectedMedia
import io.github.prateekthakur272.magnet.domain.model.DetectedMediaKind
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Classifies WebView network requests into downloadable videos, streams, audio, or files.
 */
@Singleton
class MediaSniffer @Inject constructor() {

    private val videoExtensions = setOf("mp4", "webm", "mkv", "mov", "avi", "flv", "3gp")
    private val streamExtensions = setOf("m3u8", "mpd")
    private val audioExtensions = setOf("mp3", "m4a", "opus", "ogg", "flac", "aac", "wav")
    private val fileExtensions = setOf("zip", "rar", "7z", "tar", "gz", "apk", "pdf", "iso")

    fun inspect(url: String, mimeType: String? = null): DetectedMedia? {
        if (!url.startsWith("http://", ignoreCase = true) && !url.startsWith("https://", ignoreCase = true)) {
            return null
        }
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return null
        val path = uri.path.orEmpty()
        val lastSegment = path.substringAfterLast('/', "")
        val extension = lastSegment.substringAfterLast('.', "").lowercase()

        val kind = when {
            extension in streamExtensions -> DetectedMediaKind.STREAM
            extension in videoExtensions -> DetectedMediaKind.VIDEO
            extension in audioExtensions -> DetectedMediaKind.AUDIO
            extension in fileExtensions -> DetectedMediaKind.FILE
            mimeType?.startsWith("video/", ignoreCase = true) == true -> DetectedMediaKind.VIDEO
            mimeType?.startsWith("audio/", ignoreCase = true) == true -> DetectedMediaKind.AUDIO
            mimeType?.contains("mpegurl", ignoreCase = true) == true -> DetectedMediaKind.STREAM
            mimeType?.contains("dash+xml", ignoreCase = true) == true -> DetectedMediaKind.STREAM
            else -> return null
        }

        // Skip tiny playlist segment files (.ts/.m4s) when sniffing streams
        if (extension == "ts" || extension == "m4s") return null

        val fileName = lastSegment.ifBlank {
            "${kind.name.lowercase()}_${uri.host.orEmpty()}"
        }

        return DetectedMedia(
            url = url,
            fileName = fileName,
            kind = kind,
            mimeType = mimeType,
        )
    }
}
