package io.github.prateekthakur272.magnet.domain.model

enum class DownloadStatus {
    QUEUED,
    RESOLVING,
    DOWNLOADING,
    PAUSED,
    VERIFYING,
    COMPLETED,
    ERROR,
}
