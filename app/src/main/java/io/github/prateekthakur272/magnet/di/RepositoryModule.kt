package io.github.prateekthakur272.magnet.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.prateekthakur272.magnet.data.repository.DataStoreSettingsRepository
import io.github.prateekthakur272.magnet.data.repository.RoomBrowserRepository
import io.github.prateekthakur272.magnet.data.repository.RoomDownloadRepository
import io.github.prateekthakur272.magnet.data.repository.RoomFeedRepository
import io.github.prateekthakur272.magnet.domain.repository.BrowserRepository
import io.github.prateekthakur272.magnet.domain.repository.DownloadRepository
import io.github.prateekthakur272.magnet.domain.repository.FeedRepository
import io.github.prateekthakur272.magnet.domain.repository.SettingsRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindDownloadRepository(
        impl: RoomDownloadRepository,
    ): DownloadRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        impl: DataStoreSettingsRepository,
    ): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindBrowserRepository(
        impl: RoomBrowserRepository,
    ): BrowserRepository

    @Binds
    @Singleton
    abstract fun bindFeedRepository(
        impl: RoomFeedRepository,
    ): FeedRepository
}
