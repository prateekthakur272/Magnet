package io.github.prateekthakur272.magnet.domain.usecase

import io.github.prateekthakur272.magnet.domain.model.PauseReason
import io.github.prateekthakur272.magnet.domain.repository.DownloadRepository
import javax.inject.Inject

class PauseAllDownloadsUseCase @Inject constructor(
    private val repository: DownloadRepository,
) {
    suspend operator fun invoke(reason: PauseReason = PauseReason.USER) {
        repository.pauseAll(reason)
    }
}
