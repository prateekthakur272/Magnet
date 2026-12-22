package io.github.prateekthakur272.magnet.data.mapper

import io.github.prateekthakur272.magnet.data.local.db.entity.DownloadEntity
import io.github.prateekthakur272.magnet.domain.model.DownloadItem

fun DownloadEntity.toDomain(): DownloadItem = DownloadItem(
    id = id,
    title = title,
    sourceUrl = sourceUrl,
    kind = kind,
    status = status,
    pauseReason = pauseReason,
    bytesDownloaded = bytesDownloaded,
    totalBytes = totalBytes,
    speedBytesPerSec = speedBytesPerSec,
    saveUri = saveUri,
    mimeType = mimeType,
    videoFormat = videoFormat,
    errorMessage = errorMessage,
    addedAtEpochMs = addedAtEpochMs,
)

fun DownloadItem.toEntity(
    fileName: String? = null,
    supportsRange: Boolean = false,
    retryCount: Int = 0,
    completedAtEpochMs: Long? = null,
): DownloadEntity = DownloadEntity(
    id = id,
    title = title,
    sourceUrl = sourceUrl,
    kind = kind,
    status = status,
    pauseReason = pauseReason,
    bytesDownloaded = bytesDownloaded,
    totalBytes = totalBytes,
    speedBytesPerSec = speedBytesPerSec,
    saveUri = saveUri,
    fileName = fileName,
    mimeType = mimeType,
    videoFormat = videoFormat,
    supportsRange = supportsRange,
    retryCount = retryCount,
    errorMessage = errorMessage,
    addedAtEpochMs = addedAtEpochMs,
    completedAtEpochMs = completedAtEpochMs,
)
