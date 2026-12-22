package io.github.prateekthakur272.magnet.domain.usecase

import io.github.prateekthakur272.magnet.domain.repository.DownloadRepository
import javax.inject.Inject

class RemoveDownloadUseCase @Inject constructor(
    private val repository: DownloadRepository,
) {
    suspend operator fun invoke(id: String, deleteFiles: Boolean = false) {
        repository.remove(id, deleteFiles)
    }
}
