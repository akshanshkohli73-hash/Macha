package com.macha.core.lyrics.di

import com.macha.core.lyrics.provider.LrcLibProvider
import com.macha.core.lyrics.provider.LyricsProvider
import dagger.Binds
import dagger.Module
import dagger.multibindings.IntoSet
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class LyricsModule {
    /** Provider order is determined by the repository; add new providers here via @IntoSet. */
    @Binds
    @IntoSet
    abstract fun bindLrcLib(impl: LrcLibProvider): LyricsProvider
}
