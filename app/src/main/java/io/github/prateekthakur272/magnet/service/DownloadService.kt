package io.github.prateekthakur272.magnet.service

import android.annotation.SuppressLint
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.os.PowerManager
import dagger.hilt.android.AndroidEntryPoint
import io.github.prateekthakur272.magnet.domain.model.DownloadStatus
import io.github.prateekthakur272.magnet.domain.repository.DownloadRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class DownloadService : Service() {

    private companion object {
        const val WAKE_LOCK_TAG = "magnet:download_service"
        const val WAKE_LOCK_TIMEOUT_MS = 15L * 60L * 1000L
    }

    @Inject
    lateinit var downloadRepository: DownloadRepository

    @Inject
    lateinit var downloadCoordinator: DownloadCoordinator

    @Inject
    lateinit var notificationHelper: DownloadNotificationHelper

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var lastNotifyTimeMs = 0L
    private var wakeLock: PowerManager.WakeLock? = null
    private var previousStatuses: Map<String, DownloadStatus> = emptyMap()

    override fun onCreate() {
        super.onCreate()
        val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager
        wakeLock = powerManager?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, WAKE_LOCK_TAG)?.apply {
            setReferenceCounted(false)
        }
        val initial = notificationHelper.buildSummaryNotification(emptyList())
        startForeground(DownloadNotificationHelper.PROGRESS_NOTIFICATION_ID, initial)
        observeDownloads()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            DownloadNotificationHelper.ACTION_PAUSE_ALL -> {
                serviceScope.launch {
                    downloadCoordinator.pauseAll()
                }
            }
            DownloadNotificationHelper.ACTION_RESUME_ALL -> {
                serviceScope.launch {
                    downloadCoordinator.resumeAll()
                }
            }
            DownloadNotificationHelper.ACTION_STOP -> {
                serviceScope.launch {
                    downloadCoordinator.pauseAll()
                    releaseWakeLock()
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
                return START_NOT_STICKY
            }
            else -> {
                downloadCoordinator.dispatchQueued()
            }
        }
        return START_STICKY
    }

    override fun onTimeout(startId: Int, fgsType: Int) {
        serviceScope.launch {
            downloadCoordinator.pauseAll()
            releaseWakeLock()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun observeDownloads() {
        serviceScope.launch {
            downloadRepository.observeDownloads().collectLatest { downloads ->
                // Detect newly completed downloads and fire calm completion notifications.
                if (previousStatuses.isNotEmpty()) {
                    downloads.forEach { item ->
                        val prev = previousStatuses[item.id]
                        if (prev != null && prev != DownloadStatus.COMPLETED && item.status == DownloadStatus.COMPLETED) {
                            notificationHelper.notifyCompleted(item)
                        }
                    }
                }
                previousStatuses = downloads.associate { it.id to it.status }

                val hasWork = downloads.any {
                    it.status == DownloadStatus.QUEUED ||
                        it.status == DownloadStatus.RESOLVING ||
                        it.status == DownloadStatus.DOWNLOADING
                }

                if (hasWork) {
                    acquireWakeLock()
                } else {
                    releaseWakeLock()
                }

                val now = System.currentTimeMillis()
                if (now - lastNotifyTimeMs >= 900L || !hasWork) {
                    lastNotifyTimeMs = now
                    val notification = notificationHelper.buildSummaryNotification(downloads)
                    notificationHelper.notify(DownloadNotificationHelper.PROGRESS_NOTIFICATION_ID, notification)
                }

                if (!hasWork && !downloadCoordinator.hasActiveJobs()) {
                    releaseWakeLock()
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
            }
        }
    }

    @SuppressLint("WakelockTimeout")
    private fun acquireWakeLock() {
        runCatching {
            wakeLock?.let { lock ->
                if (!lock.isHeld) {
                    lock.acquire(WAKE_LOCK_TIMEOUT_MS)
                }
            }
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            wakeLock?.let { lock ->
                if (lock.isHeld) lock.release()
            }
        }
    }

    override fun onDestroy() {
        releaseWakeLock()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
