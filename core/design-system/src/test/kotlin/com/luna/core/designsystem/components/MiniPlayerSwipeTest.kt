package com.luna.core.designsystem.components

import org.junit.Assert.assertEquals
import org.junit.Test

class MiniPlayerSwipeTest {

    private val width = 400f
    private val fling = 600f

    private fun decide(offset: Float, velocity: Float = 0f, next: Boolean = true, prev: Boolean = true) =
        MiniPlayerSwipe.decide(offset, velocity, width, next, prev, fling)

    @Test
    fun `dragging left past a quarter of the width skips to next`() {
        assertEquals(SwipeOutcome.NEXT, decide(offset = -120f))
    }

    @Test
    fun `dragging right past a quarter of the width goes to previous`() {
        assertEquals(SwipeOutcome.PREVIOUS, decide(offset = 120f))
    }

    @Test
    fun `a short drag without a fling does not commit`() {
        assertEquals(SwipeOutcome.NONE, decide(offset = -40f))
        assertEquals(SwipeOutcome.NONE, decide(offset = 40f))
    }

    @Test
    fun `a fast fling commits even a short drag`() {
        assertEquals(SwipeOutcome.NEXT, decide(offset = -30f, velocity = -800f))
        assertEquals(SwipeOutcome.PREVIOUS, decide(offset = 30f, velocity = 800f))
    }

    @Test
    fun `a fling in the other direction does not commit`() {
        assertEquals(SwipeOutcome.NONE, decide(offset = -30f, velocity = 800f))
    }

    @Test
    fun `no next track means a left swipe never commits`() {
        assertEquals(SwipeOutcome.NONE, decide(offset = -200f, next = false))
    }

    @Test
    fun `no previous track means a right swipe never commits`() {
        assertEquals(SwipeOutcome.NONE, decide(offset = 200f, prev = false))
    }

    @Test
    fun `no movement or no width commits nothing`() {
        assertEquals(SwipeOutcome.NONE, decide(offset = 0f, velocity = -2000f))
        assertEquals(SwipeOutcome.NONE, MiniPlayerSwipe.decide(-200f, 0f, 0f, true, true, fling))
    }

    @Test
    fun `damping applies only towards a side with nothing to skip to`() {
        // Towards next with a next track: full movement.
        assertEquals(-10f, MiniPlayerSwipe.dampedStep(-10f, 0f, canSkipNext = true, canSkipPrevious = false), 0.001f)
        // Towards next with no next track: damped.
        assertEquals(-3f, MiniPlayerSwipe.dampedStep(-10f, 0f, canSkipNext = false, canSkipPrevious = true), 0.001f)
        // Towards previous with no previous track: damped.
        assertEquals(3f, MiniPlayerSwipe.dampedStep(10f, 0f, canSkipNext = true, canSkipPrevious = false), 0.001f)
    }
}
