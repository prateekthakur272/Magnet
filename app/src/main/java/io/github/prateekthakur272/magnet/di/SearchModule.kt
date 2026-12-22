package io.github.prateekthakur272.magnet.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import io.github.prateekthakur272.magnet.domain.repository.SearchProvider
import io.github.prateekthakur272.magnet.engine.search.InternetArchiveSearchProvider

@Module
@InstallIn(SingletonComponent::class)
abstract class SearchModule {

    @Binds
    @IntoSet
    abstract fun bindInternetArchiveProvider(
        impl: InternetArchiveSearchProvider,
    ): SearchProvider
}
