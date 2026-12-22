package io.github.prateekthakur272.magnet.domain.usecase

import io.github.prateekthakur272.magnet.domain.repository.DownloadRepository
import javax.inject.Inject

class ResumeDownloadUseCase @Inject constructor(
    private val repository: DownloadRepository,
) {
    suspend operator fun invoke(id: String) {
        repository.resume(id)
    }
}
