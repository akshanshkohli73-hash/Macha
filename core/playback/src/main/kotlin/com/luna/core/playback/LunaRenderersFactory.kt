@file:OptIn(androidx.media3.common.util.UnstableApi::class)
package com.luna.core.playback

import android.content.Context
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink

/** Inserts Luna's audio-effects processor into the decode → output chain. */
class LunaRenderersFactory(
    context: Context,
    private val effects: AudioProcessor,
) : DefaultRenderersFactory(context) {

    override fun buildAudioSink(
        context: Context,
        @Suppress("UNUSED_PARAMETER") enableFloatOutput: Boolean,
        enableAudioTrackPlaybackParams: Boolean,
    ): AudioSink =
        DefaultAudioSink.Builder(context)
            .setAudioProcessorChain(DefaultAudioSink.DefaultAudioProcessorChain(effects))
            // Float output is always off. In Media3 1.4.1, DefaultAudioSink.configure() builds a
            // pipeline of only [ToFloat] when float output is used, and the user processor chain is
            // not added, so the EQ would be silently bypassed. Integer output keeps the EQ in the path.
            .setEnableFloatOutput(false)
            .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
            .build()
}
