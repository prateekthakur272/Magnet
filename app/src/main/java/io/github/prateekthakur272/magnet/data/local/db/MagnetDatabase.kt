package io.github.prateekthakur272.magnet.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import io.github.prateekthakur272.magnet.data.local.db.dao.BrowserDao
import io.github.prateekthakur272.magnet.data.local.db.dao.DownloadDao
import io.github.prateekthakur272.magnet.data.local.db.dao.FeedDao
import io.github.prateekthakur272.magnet.data.local.db.entity.BookmarkEntity
import io.github.prateekthakur272.magnet.data.local.db.entity.BrowserHistoryEntity
import io.github.prateekthakur272.magnet.data.local.db.entity.DownloadEntity
import io.github.prateekthakur272.magnet.data.local.db.entity.DownloadSegmentEntity
import io.github.prateekthakur272.magnet.data.local.db.entity.FeedEntity

@Database(
    entities = [
        DownloadEntity::class,
        DownloadSegmentEntity::class,
        BrowserHistoryEntity::class,
        BookmarkEntity::class,
        FeedEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
@TypeConverters(MagnetConverters::class)
abstract class MagnetDatabase : RoomDatabase() {
    abstract fun downloadDao(): DownloadDao
    abstract fun browserDao(): BrowserDao
    abstract fun feedDao(): FeedDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE downloads ADD COLUMN video_format TEXT")
            }
        }
    }
}
