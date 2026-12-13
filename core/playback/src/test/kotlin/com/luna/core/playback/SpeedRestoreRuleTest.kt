package com.luna.core.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SpeedRestoreRuleTest {

    @Test
    fun savedSpeedIsAppliedWhenTheUserHasNotChosenOne() {
        assertEquals(1.5f, SpeedRestoreRule.speedToApply(1.5f, userChoseSpeed = false)!!, 0f)
    }

    @Test
    fun aUserChoiceIsNeverOverwrittenByARestore() {
        assertNull(SpeedRestoreRule.speedToApply(1.5f, userChoseSpeed = true))
    }

    @Test
    fun noSavedSpeedMeansNothingToApply() {
        assertNull(SpeedRestoreRule.speedToApply(null, userChoseSpeed = false))
    }

    @Test
    fun aStoredSpeedOutOfRangeIsClamped() {
        assertEquals(PlaybackConnection.MAX_SPEED, SpeedRestoreRule.speedToApply(9f, userChoseSpeed = false)!!, 0f)
    }
}
