package com.luna.core.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackSpeedTest {

    @Test
    fun speedNeverChangesPitch() {
        for (speed in listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f)) {
            val p = PlaybackConnection.playbackParametersFor(speed)
            assertEquals("speed $speed", speed, p.speed, 0f)
            assertEquals("pitch must stay 1.0 at speed $speed", 1f, p.pitch, 0f)
        }
    }

    @Test
    fun speedIsClampedToSupportedRange() {
        assertEquals(PlaybackConnection.MIN_SPEED, PlaybackConnection.playbackParametersFor(0.1f).speed, 0f)
        assertEquals(PlaybackConnection.MAX_SPEED, PlaybackConnection.playbackParametersFor(9f).speed, 0f)
        assertEquals(1f, PlaybackConnection.playbackParametersFor(9f).pitch, 0f)
    }
}
