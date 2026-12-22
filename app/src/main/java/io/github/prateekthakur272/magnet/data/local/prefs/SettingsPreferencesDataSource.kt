package io.github.prateekthakur272.magnet.data.local.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import io.github.prateekthakur272.magnet.domain.model.AppIcon
import io.github.prateekthakur272.magnet.domain.model.AppSettings
import io.github.prateekthakur272.magnet.domain.model.VideoFormatOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsPreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    private object Keys {
        val WIFI_ONLY = booleanPreferencesKey("wifi_only")
        val CHARGING_ONLY = booleanPreferencesKey("charging_only")
        val MAX_CONCURRENT_DOWNLOADS = intPreferencesKey("max_concurrent_downloads")
        val AUTO_RESUME_AFTER_RESTART = booleanPreferencesKey("auto_resume_after_restart")
        val VIDEO_FORMAT = stringPreferencesKey("video_format")
        val SEED_AFTER_COMPLETE = booleanPreferencesKey("seed_after_complete")
        val SCHEDULE_ENABLED = booleanPreferencesKey("schedule_enabled")
        val SCHEDULE_START_HOUR = intPreferencesKey("schedule_start_hour")
        val SCHEDULE_END_HOUR = intPreferencesKey("schedule_end_hour")
        val APP_ICON = stringPreferencesKey("app_icon")
        val ENABLED_APP_ICONS = stringSetPreferencesKey("enabled_app_icons")
    }

    val settings: Flow<AppSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            AppSettings(
                wifiOnly = prefs[Keys.WIFI_ONLY] ?: false,
                chargingOnly = prefs[Keys.CHARGING_ONLY] ?: false,
                maxConcurrentDownloads = prefs[Keys.MAX_CONCURRENT_DOWNLOADS] ?: 3,
                autoResumeAfterRestart = prefs[Keys.AUTO_RESUME_AFTER_RESTART] ?: true,
                videoFormat = prefs[Keys.VIDEO_FORMAT]?.let { raw ->
                    runCatching { VideoFormatOption.valueOf(raw) }.getOrNull()
                } ?: VideoFormatOption.BEST,
                seedAfterComplete = prefs[Keys.SEED_AFTER_COMPLETE] ?: false,
                scheduleEnabled = prefs[Keys.SCHEDULE_ENABLED] ?: false,
                scheduleStartHour = prefs[Keys.SCHEDULE_START_HOUR] ?: 22,
                scheduleEndHour = prefs[Keys.SCHEDULE_END_HOUR] ?: 6,
                appIcon = prefs[Keys.APP_ICON]?.let { raw ->
                    runCatching { AppIcon.valueOf(raw) }.getOrNull()
                } ?: AppIcon.DEFAULT,
                enabledAppIcons = prefs[Keys.ENABLED_APP_ICONS]?.mapNotNull { raw ->
                    runCatching { AppIcon.valueOf(raw) }.getOrNull()
                }?.toSet()?.takeIf { it.isNotEmpty() }
                    ?: setOf(
                        prefs[Keys.APP_ICON]?.let { raw ->
                            runCatching { AppIcon.valueOf(raw) }.getOrNull()
                        } ?: AppIcon.DEFAULT
                    ),
            )
        }

    suspend fun setWifiOnly(enabled: Boolean) {
        dataStore.edit { it[Keys.WIFI_ONLY] = enabled }
    }

    suspend fun setChargingOnly(enabled: Boolean) {
        dataStore.edit { it[Keys.CHARGING_ONLY] = enabled }
    }

    suspend fun setMaxConcurrentDownloads(limit: Int) {
        dataStore.edit { it[Keys.MAX_CONCURRENT_DOWNLOADS] = limit.coerceIn(1, 10) }
    }

    suspend fun setAutoResumeAfterRestart(enabled: Boolean) {
        dataStore.edit { it[Keys.AUTO_RESUME_AFTER_RESTART] = enabled }
    }

    suspend fun setVideoFormat(format: VideoFormatOption) {
        dataStore.edit { it[Keys.VIDEO_FORMAT] = format.name }
    }

    suspend fun setSeedAfterComplete(enabled: Boolean) {
        dataStore.edit { it[Keys.SEED_AFTER_COMPLETE] = enabled }
    }

    suspend fun setSchedule(enabled: Boolean, startHour: Int, endHour: Int) {
        dataStore.edit {
            it[Keys.SCHEDULE_ENABLED] = enabled
            it[Keys.SCHEDULE_START_HOUR] = startHour.coerceIn(0, 23)
            it[Keys.SCHEDULE_END_HOUR] = endHour.coerceIn(0, 23)
        }
    }

    suspend fun setAppIcon(icon: AppIcon) {
        dataStore.edit {
            it[Keys.APP_ICON] = icon.name
            it[Keys.ENABLED_APP_ICONS] = setOf(icon.name)
        }
    }

    suspend fun setEnabledAppIcons(icons: Set<AppIcon>) {
        val safeIcons = icons.ifEmpty { setOf(AppIcon.DEFAULT) }
        dataStore.edit {
            it[Keys.APP_ICON] = safeIcons.first().name
            it[Keys.ENABLED_APP_ICONS] = safeIcons.map { icon -> icon.name }.toSet()
        }
    }
}
