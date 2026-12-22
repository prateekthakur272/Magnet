package io.github.prateekthakur272.magnet.engine.backup

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.prateekthakur272.magnet.di.IoDispatcher
import io.github.prateekthakur272.magnet.domain.model.VideoFormatOption
import io.github.prateekthakur272.magnet.domain.repository.FeedRepository
import io.github.prateekthakur272.magnet.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val feedRepository: FeedRepository,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    suspend fun exportToUri(destinationUri: Uri): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            val settings = settingsRepository.observeSettings().first()
            val feeds = feedRepository.observeFeeds().first()

            val root = JSONObject().apply {
                put("version", 1)
                put(
                    "settings",
                    JSONObject().apply {
                        put("wifiOnly", settings.wifiOnly)
                        put("chargingOnly", settings.chargingOnly)
                        put("maxConcurrentDownloads", settings.maxConcurrentDownloads)
                        put("autoResumeAfterRestart", settings.autoResumeAfterRestart)
                        put("videoFormat", settings.videoFormat.name)
                        put("seedAfterComplete", settings.seedAfterComplete)
                        put("scheduleEnabled", settings.scheduleEnabled)
                        put("scheduleStartHour", settings.scheduleStartHour)
                        put("scheduleEndHour", settings.scheduleEndHour)
                    },
                )
                put(
                    "feeds",
                    JSONArray().apply {
                        feeds.forEach { feed ->
                            put(
                                JSONObject().apply {
                                    put("url", feed.url)
                                    put("title", feed.title)
                                    put("enabled", feed.enabled)
                                },
                            )
                        }
                    },
                )
            }

            context.contentResolver.openOutputStream(destinationUri)?.use { output ->
                output.write(root.toString(2).toByteArray(Charsets.UTF_8))
            } ?: error("Could not open backup destination")
        }
    }

    suspend fun importFromUri(sourceUri: Uri): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            val text = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                input.readBytes().toString(Charsets.UTF_8)
            } ?: error("Could not read backup file")

            val root = JSONObject(text)
            root.optJSONObject("settings")?.let { obj ->
                if (obj.has("wifiOnly")) settingsRepository.setWifiOnly(obj.optBoolean("wifiOnly"))
                if (obj.has("chargingOnly")) settingsRepository.setChargingOnly(obj.optBoolean("chargingOnly"))
                if (obj.has("maxConcurrentDownloads")) {
                    settingsRepository.setMaxConcurrentDownloads(obj.optInt("maxConcurrentDownloads", 3))
                }
                if (obj.has("autoResumeAfterRestart")) {
                    settingsRepository.setAutoResumeAfterRestart(obj.optBoolean("autoResumeAfterRestart", true))
                }
                obj.optString("videoFormat").takeIf { it.isNotBlank() }?.let { raw ->
                    runCatching { VideoFormatOption.valueOf(raw) }.getOrNull()?.let {
                        settingsRepository.setVideoFormat(it)
                    }
                }
                if (obj.has("seedAfterComplete")) {
                    settingsRepository.setSeedAfterComplete(obj.optBoolean("seedAfterComplete", false))
                }
                if (obj.has("scheduleEnabled")) {
                    settingsRepository.setSchedule(
                        enabled = obj.optBoolean("scheduleEnabled", false),
                        startHour = obj.optInt("scheduleStartHour", 22),
                        endHour = obj.optInt("scheduleEndHour", 6),
                    )
                }
            }

            root.optJSONArray("feeds")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val url = obj.optString("url").takeIf { it.isNotBlank() } ?: continue
                    val title = obj.optString("title").takeIf { it.isNotBlank() }
                    feedRepository.addFeed(url, title)
                }
            }
            Unit
        }
    }
}
