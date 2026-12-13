package com.luna.core.playback

import androidx.media3.common.Player
import com.luna.core.domain.model.RepeatMode
import org.junit.Assert.assertEquals
import org.junit.Test

class RepeatModeMappingTest {

    @Test
    fun everyModeRoundTripsThroughMedia3() {
        for (mode in RepeatMode.values()) {
            assertEquals(mode, PlaybackConnection.repeatModeFromPlayer(PlaybackConnection.repeatModeToPlayer(mode)))
        }
    }

    @Test
    fun unknownPlayerValuesFallBackToOff() {
        assertEquals(RepeatMode.OFF, PlaybackConnection.repeatModeFromPlayer(Player.REPEAT_MODE_OFF))
        assertEquals(RepeatMode.OFF, PlaybackConnection.repeatModeFromPlayer(99))
    }

    @Test
    fun modesMapToTheMatchingMedia3Constants() {
        assertEquals(Player.REPEAT_MODE_ONE, PlaybackConnection.repeatModeToPlayer(RepeatMode.ONE))
        assertEquals(Player.REPEAT_MODE_ALL, PlaybackConnection.repeatModeToPlayer(RepeatMode.ALL))
    }
}
