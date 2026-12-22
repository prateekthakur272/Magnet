package io.github.prateekthakur272.magnet.data.local.db

import androidx.room.TypeConverter
import io.github.prateekthakur272.magnet.domain.model.DownloadKind
import io.github.prateekthakur272.magnet.domain.model.DownloadStatus
import io.github.prateekthakur272.magnet.domain.model.PauseReason
import io.github.prateekthakur272.magnet.domain.model.VideoFormatOption

class MagnetConverters {

    @TypeConverter
    fun fromDownloadKind(value: DownloadKind): String = value.name

    @TypeConverter
    fun toDownloadKind(value: String): DownloadKind =
        runCatching { DownloadKind.valueOf(value) }.getOrDefault(DownloadKind.HTTP)

    @TypeConverter
    fun fromDownloadStatus(value: DownloadStatus): String = value.name

    @TypeConverter
    fun toDownloadStatus(value: String): DownloadStatus =
        runCatching { DownloadStatus.valueOf(value) }.getOrDefault(DownloadStatus.PAUSED)

    @TypeConverter
    fun fromPauseReason(value: PauseReason?): String? = value?.name

    @TypeConverter
    fun toPauseReason(value: String?): PauseReason? =
        value?.let { runCatching { PauseReason.valueOf(it) }.getOrNull() }

    @TypeConverter
    fun fromVideoFormatOption(value: VideoFormatOption?): String? = value?.name

    @TypeConverter
    fun toVideoFormatOption(value: String?): VideoFormatOption? =
        value?.let { runCatching { VideoFormatOption.valueOf(it) }.getOrNull() }
}
