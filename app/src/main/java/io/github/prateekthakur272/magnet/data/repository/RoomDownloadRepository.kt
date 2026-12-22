package io.github.prateekthakur272.magnet.data.repository

import android.net.Uri
import io.github.prateekthakur272.magnet.data.local.db.dao.DownloadDao
import io.github.prateekthakur272.magnet.data.local.db.entity.DownloadEntity
import io.github.prateekthakur272.magnet.data.mapper.toDomain
import io.github.prateekthakur272.magnet.domain.model.DownloadItem
import io.github.prateekthakur272.magnet.domain.model.DownloadKind
import io.github.prateekthakur272.magnet.domain.model.DownloadStatus
import io.github.prateekthakur272.magnet.domain.model.PauseReason
import io.github.prateekthakur272.magnet.domain.model.VideoFormatOption
import io.github.prateekthakur272.magnet.domain.repository.DownloadRepository
import io.github.prateekthakur272.magnet.service.DownloadCoordinator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomDownloadRepository @Inject constructor(
    private val downloadDao: DownloadDao,
    private val downloadCoordinator: DownloadCoordinator,
) : DownloadRepository {

    override fun observeDownloads(): Flow<List<DownloadItem>> =
        downloadDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeDownload(id: String): Flow<DownloadItem?> =
        downloadDao.observeById(id).map { it?.toDomain() }

    override suspend fun enqueue(
        url: String,
        title: String?,
        kind: DownloadKind,
        videoFormat: VideoFormatOption?,
    ): String {
        val id = UUID.randomUUID().toString()
        val resolvedTitle = title
            ?: url.substringAfterLast('/').substringBefore('?').ifBlank { url }
        downloadDao.upsert(
            DownloadEntity(
                id = id,
                title = resolvedTitle,
                sourceUrl = url,
                kind = kind,
                status = DownloadStatus.QUEUED,
                videoFormat = videoFormat,
                addedAtEpochMs = System.currentTimeMillis(),
            ),
        )
        downloadCoordinator.dispatchQueued()
        return id
    }

    override suspend fun pause(id: String, reason: PauseReason) {
        downloadCoordinator.cancelJob(id)
        downloadDao.pauseIfActive(id = id, pauseReason = reason)
    }

    override suspend fun resume(id: String) {
        downloadDao.resumeIfPausedOrError(id = id)
        downloadCoordinator.dispatchQueued()
    }

    override suspend fun remove(id: String, deleteFiles: Boolean) {
        downloadCoordinator.cancelJob(id)
        downloadCoordinator.removeTorrentFromSession(id, deleteFiles)
        if (deleteFiles) {
            val entity = downloadDao.getById(id)
            val path = entity?.saveUri?.let { runCatching { Uri.parse(it).path }.getOrNull() }
            if (!path.isNullOrBlank()) {
                val target = File(path)
                val part = File("$path.magnet.part")
                runCatching { if (target.exists()) target.deleteRecursively() }
                runCatching { if (part.exists()) part.delete() }
            }
        }
        downloadDao.deleteById(id = id)
    }

    override suspend fun pauseAll(reason: PauseReason) {
        downloadCoordinator.pauseAll(reason)
    }

    override suspend fun resumeAll() {
        downloadCoordinator.resumeAll()
    }
}
