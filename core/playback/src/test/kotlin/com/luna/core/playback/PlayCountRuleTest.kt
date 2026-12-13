package com.luna.core.playback

import androidx.media3.common.Player
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayCountRuleTest {

    private val auto = Player.MEDIA_ITEM_TRANSITION_REASON_AUTO
    private val seek = Player.MEDIA_ITEM_TRANSITION_REASON_SEEK
    private val playlistChanged = Player.MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED
    private val repeat = Player.MEDIA_ITEM_TRANSITION_REASON_REPEAT

    @Test
    fun userRequestedTransitionsCount() {
        assertTrue(PlayCountRule.shouldCount(auto, playWhenReady = true))
        assertTrue(PlayCountRule.shouldCount(seek, playWhenReady = true))
        assertTrue(PlayCountRule.shouldCount(playlistChanged, playWhenReady = true))
    }

    @Test
    fun restoringASavedQueueDoesNotCount() {
        // QueuePersistence.restore loads items paused; no reason may count while paused.
        for (reason in listOf(playlistChanged, auto, seek)) {
            assertFalse("reason $reason while paused", PlayCountRule.shouldCount(reason, playWhenReady = false))
        }
    }

    @Test
    fun repeatOneLoopDoesNotCountAgain() {
        assertFalse(PlayCountRule.shouldCount(repeat, playWhenReady = true))
    }
}
