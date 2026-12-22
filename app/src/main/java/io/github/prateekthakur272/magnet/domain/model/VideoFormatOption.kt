package io.github.prateekthakur272.magnet.domain.model

enum class VideoFormatOption(val label: String, val ytDlpFormat: String) {
    BEST("Best", "best[ext=mp4]/best"),
    P1080("1080p", "best[height<=1080][ext=mp4]/best[height<=1080]/best"),
    P720("720p", "best[height<=720][ext=mp4]/best[height<=720]/best"),
    P480("480p", "best[height<=480][ext=mp4]/best[height<=480]/best"),
    AUDIO_M4A("Audio (M4A)", "bestaudio[ext=m4a]/bestaudio"),
}
