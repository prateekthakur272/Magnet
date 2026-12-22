package io.github.prateekthakur272.magnet.presentation.transfers

import io.github.prateekthakur272.magnet.domain.model.DownloadItem
import io.github.prateekthakur272.magnet.domain.model.DownloadStatus
import io.github.prateekthakur272.magnet.domain.model.PauseReason

enum class TransferFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    PAUSED("Paused"),
    DONE("Done"),
    ERRORS("Errors"),
}

data class TransfersUiState(
    val downloads: List<DownloadItem> = emptyList(),
    val selectedFilter: TransferFilter = TransferFilter.ALL,
    val blockingReason: PauseReason? = null,
    val totalSpeedBytesPerSec: Long = 0L,
    val activeCount: Int = 0,
    val pausedCount: Int = 0,
    val isLoading: Boolean = false,
) {
    val filteredDownloads: List<DownloadItem>
        get() = when (selectedFilter) {
            TransferFilter.ALL -> downloads
            TransferFilter.ACTIVE -> downloads.filter {
                it.status == DownloadStatus.QUEUED ||
                    it.status == DownloadStatus.RESOLVING ||
                    it.status == DownloadStatus.DOWNLOADING ||
                    it.status == DownloadStatus.VERIFYING
            }
            TransferFilter.PAUSED -> downloads.filter { it.status == DownloadStatus.PAUSED }
            TransferFilter.DONE -> downloads.filter { it.status == DownloadStatus.COMPLETED }
            TransferFilter.ERRORS -> downloads.filter { it.status == DownloadStatus.ERROR }
        }
}
