package io.github.prateekthakur272.magnet.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.prateekthakur272.magnet.engine.stream.HlsStreamEngine
import io.github.prateekthakur272.magnet.engine.stream.StreamEngine
import io.github.prateekthakur272.magnet.engine.torrent.LibtorrentEngine
import io.github.prateekthakur272.magnet.engine.torrent.TorrentEngine
import io.github.prateekthakur272.magnet.engine.video.VideoSiteEngine
import io.github.prateekthakur272.magnet.engine.video.YtDlpVideoEngine
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class EngineModule {

    @Binds
    @Singleton
    abstract fun bindTorrentEngine(
        impl: LibtorrentEngine,
    ): TorrentEngine

    @Binds
    @Singleton
    abstract fun bindVideoSiteEngine(
        impl: YtDlpVideoEngine,
    ): VideoSiteEngine

    @Binds
    @Singleton
    abstract fun bindStreamEngine(
        impl: HlsStreamEngine,
    ): StreamEngine
}
