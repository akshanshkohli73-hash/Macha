package com.luna.core.playback

import androidx.media3.common.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PendingPlayCountTest {

    private val auto = Player.MEDIA_ITEM_TRANSITION_REASON_AUTO
    private val playlistChanged = Player.MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED
    private val seek = Player.MEDIA_ITEM_TRANSITION_REASON_SEEK
    private val repeat = Player.MEDIA_ITEM_TRANSITION_REASON_REPEAT

    @Test
    fun restoredPausedTrackIsCountedWhenTheUserPressesPlay() {
        val p = PendingPlayCount()
        assertNull(p.onTransition("a", playlistChanged, playWhenReady = false))
        assertEquals("a", p.onPlayStarted("a"))
    }

    @Test
    fun aPlayStartedFromANormalLoadIsCountedOnlyOnce() {
        val p = PendingPlayCount()
        assertEquals("a", p.onTransition("a", playlistChanged, playWhenReady = true))
        assertNull("the transition already counted this play", p.onPlayStarted("a"))
    }

    @Test
    fun pausingAndResumingTheSameTrackDoesNotCountAgain() {
        val p = PendingPlayCount()
        p.onTransition("a", playlistChanged, playWhenReady = false)
        assertEquals("a", p.onPlayStarted("a"))
        assertNull(p.onPlayStarted("a"))
        assertNull(p.onPlayStarted("a"))
    }

    @Test
    fun skippingWhilePausedMakesTheNewTrackPending() {
        val p = PendingPlayCount()
        p.onTransition("a", playlistChanged, playWhenReady = false)
        assertNull(p.onTransition("b", seek, playWhenReady = false))
        assertNull("the earlier track was replaced and must not count", p.onPlayStarted("a"))
        assertEquals("b", p.onPlayStarted("b"))
    }

    @Test
    fun aPlayedTransitionClearsAnEarlierPendingTrack() {
        val p = PendingPlayCount()
        p.onTransition("a", playlistChanged, playWhenReady = false)
        assertEquals("b", p.onTransition("b", auto, playWhenReady = true))
        assertNull(p.onPlayStarted("a"))
        assertNull(p.onPlayStarted("b"))
    }

    @Test
    fun repeatOneLoopDoesNotChangeThePendingTrack() {
        val p = PendingPlayCount()
        p.onTransition("a", playlistChanged, playWhenReady = false)
        assertNull(p.onTransition("a", repeat, playWhenReady = false))
        assertEquals("a", p.pending)
        assertEquals("a", p.onPlayStarted("a"))
    }

    @Test
    fun aPendingTrackThatIsNoLongerCurrentIsNotCounted() {
        val p = PendingPlayCount()
        p.onTransition("a", playlistChanged, playWhenReady = false)
        assertNull(p.onPlayStarted(null))
        assertEquals("a", p.pending)
    }

    @Test
    fun aReplacedQueueWhilePlayingCountsTheNewFirstTrackOnce() {
        val p = PendingPlayCount()
        assertEquals("x", p.onTransition("x", playlistChanged, playWhenReady = true))
        assertNull(p.onPlayStarted("x"))
    }
}
