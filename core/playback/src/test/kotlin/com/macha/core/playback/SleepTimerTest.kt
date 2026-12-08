package com.macha.core.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SleepTimerTest {

    @Test
    fun `inactive timer reports no remaining time`() {
        val timer = SleepTimer()
        assertFalse(timer.isActive)
        assertNull(timer.remainingMs(0))
        assertFalse(timer.isExpired(0))
    }

    @Test
    fun `remaining time counts down and clamps at zero`() {
        val timer = SleepTimer()
        timer.start(durationMs = 10_000, nowMs = 1_000)
        assertEquals(10_000L, timer.remainingMs(1_000))
        assertEquals(4_000L, timer.remainingMs(7_000))
        assertEquals(0L, timer.remainingMs(99_000))
    }

    @Test
    fun `expires exactly at the deadline`() {
        val timer = SleepTimer()
        timer.start(durationMs = 5_000, nowMs = 0)
        assertFalse(timer.isExpired(4_999))
        assertTrue(timer.isExpired(5_000))
    }

    @Test
    fun `cancel clears the timer`() {
        val timer = SleepTimer()
        timer.start(60_000, 0)
        timer.cancel()
        assertFalse(timer.isActive)
        assertNull(timer.remainingMs(1))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `non-positive duration is rejected`() {
        SleepTimer().start(0, 0)
    }
}
