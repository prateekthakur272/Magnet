package io.github.prateekthakur272.magnet.presentation.transfers

import io.github.prateekthakur272.magnet.domain.model.DownloadItem
import io.github.prateekthakur272.magnet.domain.model.DownloadKind
import io.github.prateekthakur272.magnet.domain.model.DownloadStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TransfersUiStateTest {

    private fun item(id: String, status: DownloadStatus, downloaded: Long = 0L, total: Long? = null) =
        DownloadItem(
            id = id,
            title = "Item $id",
            sourceUrl = "https://example.com/$id",
            kind = DownloadKind.HTTP,
            status = status,
            bytesDownloaded = downloaded,
            totalBytes = total,
        )

    @Test
    fun progress_computesClampedRatioOrNull() {
        assertNull(item("1", DownloadStatus.QUEUED, 50L, null).progress)
        assertNull(item("2", DownloadStatus.QUEUED, 50L, 0L).progress)
        assertEquals(0.5f, item("3", DownloadStatus.DOWNLOADING, 50L, 100L).progress)
        assertEquals(1.0f, item("4", DownloadStatus.DOWNLOADING, 150L, 100L).progress)
    }

    @Test
    fun filteredDownloads_filtersByStatus() {
        val list = listOf(
            item("a", DownloadStatus.DOWNLOADING),
            item("b", DownloadStatus.QUEUED),
            item("c", DownloadStatus.PAUSED),
            item("d", DownloadStatus.COMPLETED),
            item("e", DownloadStatus.ERROR),
        )

        assertEquals(5, TransfersUiState(list, TransferFilter.ALL).filteredDownloads.size)
        assertEquals(listOf("a", "b"), TransfersUiState(list, TransferFilter.ACTIVE).filteredDownloads.map { it.id })
        assertEquals(listOf("c"), TransfersUiState(list, TransferFilter.PAUSED).filteredDownloads.map { it.id })
        assertEquals(listOf("d"), TransfersUiState(list, TransferFilter.DONE).filteredDownloads.map { it.id })
        assertEquals(listOf("e"), TransfersUiState(list, TransferFilter.ERRORS).filteredDownloads.map { it.id })
    }
}
