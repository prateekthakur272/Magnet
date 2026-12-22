package io.github.prateekthakur272.magnet.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import io.github.prateekthakur272.magnet.data.local.db.dao.DownloadDao
import io.github.prateekthakur272.magnet.di.ApplicationScope
import io.github.prateekthakur272.magnet.domain.model.DownloadStatus
import io.github.prateekthakur272.magnet.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var downloadDao: DownloadDao

    @Inject
    lateinit var downloadCoordinator: DownloadCoordinator

    @Inject
    @ApplicationScope
    lateinit var appScope: CoroutineScope

    override fun onReceive(context: Context?, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }

        val pendingResult = goAsync()
        appScope.launch {
            try {
                val shouldResume = settingsRepository.observeSettings().first().autoResumeAfterRestart
                if (!shouldResume) return@launch

                val unfinished = downloadDao.getByStatuses(
                    listOf(
                        DownloadStatus.QUEUED,
                        DownloadStatus.RESOLVING,
                        DownloadStatus.DOWNLOADING,
                    ),
                )
                if (unfinished.isNotEmpty()) {
                    unfinished.forEach { entity ->
                        if (entity.status != DownloadStatus.QUEUED) {
                            downloadDao.updateStatus(entity.id, DownloadStatus.QUEUED)
                        }
                    }
                    downloadCoordinator.dispatchQueued()
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
