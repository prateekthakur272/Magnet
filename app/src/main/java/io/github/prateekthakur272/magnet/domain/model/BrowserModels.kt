package io.github.prateekthakur272.magnet.domain.model

data class HistoryEntry(
    val id: Long,
    val url: String,
    val title: String,
    val visitedAtEpochMs: Long,
)

data class Bookmark(
    val id: Long,
    val url: String,
    val title: String,
    val createdAtEpochMs: Long,
)

enum class DetectedMediaKind {
    VIDEO,
    STREAM,
    AUDIO,
    FILE,
}

data class DetectedMedia(
    val url: String,
    val fileName: String,
    val kind: DetectedMediaKind,
    val mimeType: String? = null,
)
