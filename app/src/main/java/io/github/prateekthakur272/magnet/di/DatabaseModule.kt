package io.github.prateekthakur272.magnet.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.prateekthakur272.magnet.data.local.db.MagnetDatabase
import io.github.prateekthakur272.magnet.data.local.db.dao.BrowserDao
import io.github.prateekthakur272.magnet.data.local.db.dao.DownloadDao
import io.github.prateekthakur272.magnet.data.local.db.dao.FeedDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideMagnetDatabase(
        @ApplicationContext context: Context,
    ): MagnetDatabase = Room.databaseBuilder(
        context,
        MagnetDatabase::class.java,
        "magnet.db",
    )
        .addMigrations(MagnetDatabase.MIGRATION_1_2)
        .build()

    @Provides
    fun provideDownloadDao(database: MagnetDatabase): DownloadDao = database.downloadDao()

    @Provides
    fun provideBrowserDao(database: MagnetDatabase): BrowserDao = database.browserDao()

    @Provides
    fun provideFeedDao(database: MagnetDatabase): FeedDao = database.feedDao()
}
