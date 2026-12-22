package io.github.prateekthakur272.magnet.domain.model

data class DownloadItem(
    val id: String,
    val title: String,
    val sourceUrl: String,
    val kind: DownloadKind,
    val status: DownloadStatus,
    val pauseReason: PauseReason? = null,
    val bytesDownloaded: Long = 0L,
    val totalBytes: Long? = null,
    val speedBytesPerSec: Long = 0L,
    val saveUri: String? = null,
    val mimeType: String? = null,
    val videoFormat: VideoFormatOption? = null,
    val errorMessage: String? = null,
    val addedAtEpochMs: Long = System.currentTimeMillis(),
) {
    val progress: Float?
        get() = totalBytes?.takeIf { it > 0L }?.let { (bytesDownloaded.toFloat() / it).coerceIn(0f, 1f) }
}
