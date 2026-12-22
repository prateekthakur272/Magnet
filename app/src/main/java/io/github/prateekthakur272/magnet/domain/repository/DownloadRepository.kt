package io.github.prateekthakur272.magnet.domain.repository

import io.github.prateekthakur272.magnet.domain.model.DownloadItem
import io.github.prateekthakur272.magnet.domain.model.DownloadKind
import io.github.prateekthakur272.magnet.domain.model.PauseReason
import io.github.prateekthakur272.magnet.domain.model.VideoFormatOption
import kotlinx.coroutines.flow.Flow

interface DownloadRepository {
    fun observeDownloads(): Flow<List<DownloadItem>>
    fun observeDownload(id: String): Flow<DownloadItem?>
    suspend fun enqueue(
        url: String,
        title: String?,
        kind: DownloadKind,
        videoFormat: VideoFormatOption? = null,
    ): String
    suspend fun pause(id: String, reason: PauseReason = PauseReason.USER)
    suspend fun resume(id: String)
    suspend fun remove(id: String, deleteFiles: Boolean = false)
    suspend fun pauseAll(reason: PauseReason = PauseReason.USER)
    suspend fun resumeAll()
}
