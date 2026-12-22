package io.github.prateekthakur272.magnet.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "download_segments",
    foreignKeys = [
        ForeignKey(
            entity = DownloadEntity::class,
            parentColumns = ["id"],
            childColumns = ["download_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["download_id"]),
    ],
)
data class DownloadSegmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "download_id")
    val downloadId: String,
    @ColumnInfo(name = "segment_index")
    val segmentIndex: Int,
    @ColumnInfo(name = "start_byte")
    val startByte: Long,
    @ColumnInfo(name = "end_byte")
    val endByte: Long,
    @ColumnInfo(name = "downloaded_bytes")
    val downloadedBytes: Long = 0L,
    val completed: Boolean = false,
)
