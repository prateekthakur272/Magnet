package io.github.prateekthakur272.magnet.data.repository

import io.github.prateekthakur272.magnet.data.local.prefs.SettingsPreferencesDataSource
import io.github.prateekthakur272.magnet.domain.model.AppIcon
import io.github.prateekthakur272.magnet.domain.model.AppSettings
import io.github.prateekthakur272.magnet.domain.model.VideoFormatOption
import io.github.prateekthakur272.magnet.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStoreSettingsRepository @Inject constructor(
    private val dataSource: SettingsPreferencesDataSource,
) : SettingsRepository {

    override fun observeSettings(): Flow<AppSettings> = dataSource.settings

    override suspend fun setWifiOnly(enabled: Boolean) {
        dataSource.setWifiOnly(enabled)
    }

    override suspend fun setChargingOnly(enabled: Boolean) {
        dataSource.setChargingOnly(enabled)
    }

    override suspend fun setMaxConcurrentDownloads(limit: Int) {
        dataSource.setMaxConcurrentDownloads(limit)
    }

    override suspend fun setAutoResumeAfterRestart(enabled: Boolean) {
        dataSource.setAutoResumeAfterRestart(enabled)
    }

    override suspend fun setVideoFormat(format: VideoFormatOption) {
        dataSource.setVideoFormat(format)
    }

    override suspend fun setSeedAfterComplete(enabled: Boolean) {
        dataSource.setSeedAfterComplete(enabled)
    }

    override suspend fun setSchedule(enabled: Boolean, startHour: Int, endHour: Int) {
        dataSource.setSchedule(enabled, startHour, endHour)
    }

    override suspend fun setAppIcon(icon: AppIcon) {
        dataSource.setAppIcon(icon)
    }

    override suspend fun setEnabledAppIcons(icons: Set<AppIcon>) {
        dataSource.setEnabledAppIcons(icons)
    }
}
