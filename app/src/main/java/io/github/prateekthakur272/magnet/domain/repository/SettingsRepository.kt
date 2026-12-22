package io.github.prateekthakur272.magnet.domain.repository

import io.github.prateekthakur272.magnet.domain.model.AppIcon
import io.github.prateekthakur272.magnet.domain.model.AppSettings
import io.github.prateekthakur272.magnet.domain.model.VideoFormatOption
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings>
    suspend fun setWifiOnly(enabled: Boolean)
    suspend fun setChargingOnly(enabled: Boolean)
    suspend fun setMaxConcurrentDownloads(limit: Int)
    suspend fun setAutoResumeAfterRestart(enabled: Boolean)
    suspend fun setVideoFormat(format: VideoFormatOption)
    suspend fun setSeedAfterComplete(enabled: Boolean)
    suspend fun setSchedule(enabled: Boolean, startHour: Int, endHour: Int)
    suspend fun setAppIcon(icon: AppIcon)
    suspend fun setEnabledAppIcons(icons: Set<AppIcon>)
}
