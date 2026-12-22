package io.github.prateekthakur272.magnet.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "feeds",
    indices = [Index(value = ["url"], unique = true)],
)
data class FeedEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val url: String,
    val title: String,
    val enabled: Boolean = true,
    @ColumnInfo(name = "last_checked_at")
    val lastCheckedEpochMs: Long? = null,
)
