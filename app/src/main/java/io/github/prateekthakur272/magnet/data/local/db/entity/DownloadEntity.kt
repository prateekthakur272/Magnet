package io.github.prateekthakur272.magnet.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import io.github.prateekthakur272.magnet.domain.model.DownloadKind
import io.github.prateekthakur272.magnet.domain.model.DownloadStatus
import io.github.prateekthakur272.magnet.domain.model.PauseReason
import io.github.prateekthakur272.magnet.domain.model.VideoFormatOption

@Entity(
    tableName = "downloads",
    indices = [
        Index(value = ["status"]),
        Index(value = ["added_at"]),
    ],
)
data class DownloadEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    @ColumnInfo(name = "source_url")
    val sourceUrl: String,
    val kind: DownloadKind,
    val status: DownloadStatus,
    @ColumnInfo(name = "pause_reason")
    val pauseReason: PauseReason? = null,
    @ColumnInfo(name = "bytes_downloaded")
    val bytesDownloaded: Long = 0L,
    @ColumnInfo(name = "total_bytes")
    val totalBytes: Long? = null,
    @ColumnInfo(name = "speed_bytes_per_sec")
    val speedBytesPerSec: Long = 0L,
    @ColumnInfo(name = "save_uri")
    val saveUri: String? = null,
    @ColumnInfo(name = "file_name")
    val fileName: String? = null,
    @ColumnInfo(name = "mime_type")
    val mimeType: String? = null,
    @ColumnInfo(name = "video_format")
    val videoFormat: VideoFormatOption? = null,
    @ColumnInfo(name = "supports_range")
    val supportsRange: Boolean = false,
    @ColumnInfo(name = "retry_count")
    val retryCount: Int = 0,
    @ColumnInfo(name = "error_message")
    val errorMessage: String? = null,
    @ColumnInfo(name = "added_at")
    val addedAtEpochMs: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "completed_at")
    val completedAtEpochMs: Long? = null,
)
