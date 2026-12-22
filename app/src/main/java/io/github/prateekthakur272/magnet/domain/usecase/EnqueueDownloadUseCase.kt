package io.github.prateekthakur272.magnet.domain.usecase

import io.github.prateekthakur272.magnet.domain.model.DownloadKind
import io.github.prateekthakur272.magnet.domain.model.VideoFormatOption
import io.github.prateekthakur272.magnet.domain.repository.DownloadRepository
import javax.inject.Inject

class EnqueueDownloadUseCase @Inject constructor(
    private val repository: DownloadRepository,
) {
    suspend operator fun invoke(
        url: String,
        title: String? = null,
        kind: DownloadKind,
        videoFormat: VideoFormatOption? = null,
    ): String {
        return repository.enqueue(
            url = url.trim(),
            title = title?.trim()?.ifEmpty { null },
            kind = kind,
            videoFormat = videoFormat,
        )
    }
}
