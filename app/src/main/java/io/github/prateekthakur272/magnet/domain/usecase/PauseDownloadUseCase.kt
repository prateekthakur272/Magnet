package io.github.prateekthakur272.magnet.domain.usecase

import io.github.prateekthakur272.magnet.domain.model.PauseReason
import io.github.prateekthakur272.magnet.domain.repository.DownloadRepository
import javax.inject.Inject

class PauseDownloadUseCase @Inject constructor(
    private val repository: DownloadRepository,
) {
    suspend operator fun invoke(id: String, reason: PauseReason = PauseReason.USER) {
        repository.pause(id, reason)
    }
}
