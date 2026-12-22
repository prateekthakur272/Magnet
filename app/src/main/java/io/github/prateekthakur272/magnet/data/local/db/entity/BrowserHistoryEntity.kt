package io.github.prateekthakur272.magnet.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "browser_history",
    indices = [Index(value = ["visited_at"])],
)
data class BrowserHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val url: String,
    val title: String,
    @ColumnInfo(name = "visited_at")
    val visitedAtEpochMs: Long = System.currentTimeMillis(),
)
