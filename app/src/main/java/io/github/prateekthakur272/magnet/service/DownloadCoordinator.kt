package io.github.prateekthakur272.magnet.service

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.prateekthakur272.magnet.data.local.db.dao.DownloadDao
import io.github.prateekthakur272.magnet.di.ApplicationScope
import io.github.prateekthakur272.magnet.domain.model.DownloadKind
import io.github.prateekthakur272.magnet.domain.model.DownloadStatus
import io.github.prateekthakur272.magnet.domain.model.PauseReason
import io.github.prateekthakur272.magnet.domain.repository.SettingsRepository
import io.github.prateekthakur272.magnet.engine.governance.TransferGovernance
import io.github.prateekthakur272.magnet.engine.http.HttpDownloadEngine
import io.github.prateekthakur272.magnet.engine.stream.StreamEngine
import io.github.prateekthakur272.magnet.engine.torrent.TorrentEngine
import io.github.prateekthakur272.magnet.engine.video.VideoSiteEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DownloadCoordinator @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val downloadDao: DownloadDao,
    private val settingsRepository: SettingsRepository,
    private val httpDownloadEngine: HttpDownloadEngine,
    private val torrentEngine: TorrentEngine,
    private val videoSiteEngine: VideoSiteEngine,
    private val streamEngine: StreamEngine,
    private val transferGovernance: TransferGovernance,
    @param:ApplicationScope private val appScope: CoroutineScope,
) {
    private val activeJobs = ConcurrentHashMap<String, Job>()
    private val scheduleMutex = Mutex()
    private var lastBlockingReason: PauseReason? = null

    init {
        appScope.launch {
            transferGovernance.state
                .map { it.blockingReason }
                .distinctUntilChanged()
                .collect { reason ->
                    val previous = lastBlockingReason
                    lastBlockingReason = reason
                    if (reason != null) {
                        pauseAll(reason)
                    } else if (previous != null) {
                        // Only resume downloads paused by the rule that just cleared.
                        downloadDao.resumeByPauseReason(previous)
                        dispatchQueued()
                    }
                }
        }
    }

    fun ensureServiceRunning() {
        val intent = Intent(context, DownloadService::class.java)
        runCatching { ContextCompat.startForegroundService(context, intent) }
    }

    fun dispatchQueued() {
        appScope.launch {
            scheduleMutex.withLock {
                val blocking = transferGovernance.state.value.blockingReason
                if (blocking != null) {
                    downloadDao.pauseAllActive(blocking)
                    return@withLock
                }

                val maxConcurrent = settingsRepository.observeSettings().first().maxConcurrentDownloads
                val availableSlots = maxConcurrent - activeJobs.size
                if (availableSlots <= 0) return@withLock

                val queued = downloadDao.getByStatuses(listOf(DownloadStatus.QUEUED))
                    .filter { !activeJobs.containsKey(it.id) }
                    .take(availableSlots)

                queued.forEach { entity ->
                    ensureServiceRunning()
                    val job = appScope.launch {
                        try {
                            when (entity.kind) {
                                DownloadKind.TORRENT -> torrentEngine.download(entity)
                                DownloadKind.VIDEO -> videoSiteEngine.download(entity)
                                DownloadKind.STREAM -> streamEngine.download(entity)
                                DownloadKind.HTTP -> httpDownloadEngine.download(entity)
                            }
                        } finally {
                            activeJobs.remove(entity.id)
                            dispatchQueued()
                        }
                    }
                    activeJobs[entity.id] = job
                }
            }
        }
    }

    fun cancelJob(id: String) {
        activeJobs.remove(id)?.cancel()
    }

    fun removeTorrentFromSession(id: String, deleteFiles: Boolean) {
        torrentEngine.remove(id, deleteFiles)
    }

    fun cancelAll() {
        activeJobs.keys.toList().forEach { id ->
            activeJobs.remove(id)?.cancel()
        }
    }

    fun hasActiveJobs(): Boolean = activeJobs.isNotEmpty()

    suspend fun pauseAll(reason: PauseReason = PauseReason.USER) {
        cancelAll()
        downloadDao.pauseAllActive(reason)
    }

    suspend fun resumeAll() {
        val blocking = transferGovernance.state.value.blockingReason
        if (blocking != null) return
        downloadDao.resumeAllPaused()
        dispatchQueued()
    }
}
