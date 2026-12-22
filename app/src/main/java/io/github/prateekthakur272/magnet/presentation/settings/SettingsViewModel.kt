package io.github.prateekthakur272.magnet.presentation.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.prateekthakur272.magnet.domain.model.AppIcon
import io.github.prateekthakur272.magnet.domain.model.AppSettings
import io.github.prateekthakur272.magnet.domain.model.DownloadStatus
import io.github.prateekthakur272.magnet.domain.model.VideoFormatOption
import io.github.prateekthakur272.magnet.domain.repository.BrowserRepository
import io.github.prateekthakur272.magnet.domain.repository.DownloadRepository
import io.github.prateekthakur272.magnet.domain.repository.SettingsRepository
import io.github.prateekthakur272.magnet.engine.backup.BackupManager
import io.github.prateekthakur272.magnet.engine.governance.GovernanceState
import io.github.prateekthakur272.magnet.engine.governance.TransferGovernance
import io.github.prateekthakur272.magnet.engine.util.AppIconManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DownloadStats(
    val completedCount: Int = 0,
    val activeCount: Int = 0,
    val errorCount: Int = 0,
    val totalBytesDownloaded: Long = 0L,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @param:ApplicationContext private val appContext: Context,
    private val settingsRepository: SettingsRepository,
    private val browserRepository: BrowserRepository,
    private val backupManager: BackupManager,
    downloadRepository: DownloadRepository,
    transferGovernance: TransferGovernance,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.observeSettings()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppSettings(),
        )

    val stats: StateFlow<DownloadStats> = downloadRepository.observeDownloads()
        .map { list ->
            DownloadStats(
                completedCount = list.count { it.status == DownloadStatus.COMPLETED },
                activeCount = list.count {
                    it.status == DownloadStatus.QUEUED ||
                        it.status == DownloadStatus.RESOLVING ||
                        it.status == DownloadStatus.DOWNLOADING
                },
                errorCount = list.count { it.status == DownloadStatus.ERROR },
                totalBytesDownloaded = list.sumOf { it.bytesDownloaded },
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DownloadStats(),
        )

    val governanceState: StateFlow<GovernanceState> = transferGovernance.state

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        val osActiveIcon = AppIconManager.getActiveIcon(appContext)
        viewModelScope.launch {
            settingsRepository.setAppIcon(osActiveIcon)
        }
    }

    fun selectAppIcon(icon: AppIcon) {
        if (AppIconManager.getEnabledIcons(appContext) == setOf(icon) && settings.value.appIcon == icon) return
        viewModelScope.launch {
            AppIconManager.setEnabledIcons(appContext, setOf(icon))
            settingsRepository.setAppIcon(icon)
            _message.value = "App icon changed to ${icon.displayName}"
        }
    }

    fun setWifiOnly(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setWifiOnly(enabled) }
    }

    fun setChargingOnly(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setChargingOnly(enabled) }
    }

    fun setAutoResumeAfterRestart(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoResumeAfterRestart(enabled) }
    }

    fun setMaxConcurrentDownloads(limit: Int) {
        viewModelScope.launch { settingsRepository.setMaxConcurrentDownloads(limit) }
    }

    fun setVideoFormat(format: VideoFormatOption) {
        viewModelScope.launch { settingsRepository.setVideoFormat(format) }
    }

    fun setSeedAfterComplete(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setSeedAfterComplete(enabled) }
    }

    fun setScheduleEnabled(enabled: Boolean) {
        val current = settings.value
        viewModelScope.launch {
            settingsRepository.setSchedule(enabled, current.scheduleStartHour, current.scheduleEndHour)
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            backupManager.exportToUri(uri)
                .onSuccess { _message.value = "Backup exported" }
                .onFailure { _message.value = "Export failed: ${it.message}" }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            backupManager.importFromUri(uri)
                .onSuccess { _message.value = "Backup restored" }
                .onFailure { _message.value = "Restore failed: ${it.message}" }
        }
    }

    fun clearBrowserHistory() {
        viewModelScope.launch {
            browserRepository.clearHistory()
            _message.value = "Browser history cleared"
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
