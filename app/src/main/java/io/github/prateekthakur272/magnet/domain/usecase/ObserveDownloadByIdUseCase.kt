package io.github.prateekthakur272.magnet.domain.usecase

import io.github.prateekthakur272.magnet.domain.model.DownloadItem
import io.github.prateekthakur272.magnet.domain.repository.DownloadRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveDownloadByIdUseCase @Inject constructor(
    private val repository: DownloadRepository,
) {
    operator fun invoke(id: String): Flow<DownloadItem?> = repository.observeDownload(id)
}
