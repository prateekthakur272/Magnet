package io.github.prateekthakur272.magnet.domain.model

data class AppSettings(
    val wifiOnly: Boolean = false,
    val chargingOnly: Boolean = false,
    val maxConcurrentDownloads: Int = 3,
    val autoResumeAfterRestart: Boolean = true,
    val videoFormat: VideoFormatOption = VideoFormatOption.BEST,
    val seedAfterComplete: Boolean = false,
    val scheduleEnabled: Boolean = false,
    val scheduleStartHour: Int = 22,
    val scheduleEndHour: Int = 6,
    val appIcon: AppIcon = AppIcon.DEFAULT,
    val enabledAppIcons: Set<AppIcon> = setOf(AppIcon.DEFAULT),
)
