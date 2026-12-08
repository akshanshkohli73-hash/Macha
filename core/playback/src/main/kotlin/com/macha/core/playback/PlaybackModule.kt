package com.macha.core.playback

import com.macha.core.audiodsp.DspController
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PlaybackModule {
    /** One DSP state per process, shared by the playback service and the Audio Lab UI. */
    @Provides
    @Singleton
    fun provideDspController(): DspController = DspController()
}
