package com.luna.app.ui

import com.luna.core.domain.model.RepeatMode
import com.luna.core.lyrics.core.model.LyricLine
import com.luna.core.lyrics.core.model.LyricTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NowPlayingPolicyTest {

    @Test
    fun `two columns at 600 dp and wider, or in landscape`() {
        assertFalse(NowPlayingPolicy.useTwoColumns(360f, 740f))
        assertTrue(NowPlayingPolicy.useTwoColumns(600f, 900f))
        assertTrue(NowPlayingPolicy.useTwoColumns(800f, 1200f))
        assertTrue(NowPlayingPolicy.useTwoColumns(780f, 360f)) // landscape phone
    }

    @Test
    fun `repeat cycles off, all, one, off`() {
        assertEquals(RepeatMode.ALL, NowPlayingPolicy.nextRepeat(RepeatMode.OFF))
        assertEquals(RepeatMode.ONE, NowPlayingPolicy.nextRepeat(RepeatMode.ALL))
        assertEquals(RepeatMode.OFF, NowPlayingPolicy.nextRepeat(RepeatMode.ONE))
    }

    @Test
    fun `times show m-ss and h-mm-ss from one hour`() {
        assertEquals("0:00", NowPlayingPolicy.formatTime(0))
        assertEquals("0:00", NowPlayingPolicy.formatTime(-500))
        assertEquals("3:05", NowPlayingPolicy.formatTime(185_999))
        assertEquals("1:00:01", NowPlayingPolicy.formatTime(3_601_000))
    }

    @Test
    fun `seek fraction is zero for an unknown duration and clamped otherwise`() {
        assertEquals(0f, NowPlayingPolicy.seekFraction(5_000, 0), 0f)
        assertEquals(0.5f, NowPlayingPolicy.seekFraction(30_000, 60_000), 1e-6f)
        assertEquals(1f, NowPlayingPolicy.seekFraction(90_000, 60_000), 0f)
    }

    @Test
    fun `speed steps are named and labelled`() {
        assertEquals(listOf(0.75f, 1f, 1.25f, 1.5f, 2f), NowPlayingPolicy.SpeedSteps)
        assertEquals("1x", NowPlayingPolicy.speedLabel(1f))
        assertEquals("1.25x", NowPlayingPolicy.speedLabel(1.25f))
        assertEquals("0.75x", NowPlayingPolicy.speedLabel(0.75f))
    }

    @Test
    fun `a synced track highlights the line for the playback position`() {
        val track = LyricTrack(
            lines = listOf(
                LyricLine(timeMs = 1_000, text = "first"),
                LyricLine(timeMs = 5_000, text = "second"),
            ),
        )
        assertTrue(track.isSynced)
        assertEquals(0, track.lineIndexAt(2_000))
        assertEquals(1, track.lineIndexAt(6_000))
    }
}
