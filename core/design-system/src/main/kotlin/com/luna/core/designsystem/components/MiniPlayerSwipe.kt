package com.luna.core.designsystem.components

import kotlin.math.abs

/** What a finished horizontal drag on the mini player should do. */
enum class SwipeOutcome { NEXT, PREVIOUS, NONE }

/**
 * Decides the result of a drag on the mini player. Pure, so it is unit-tested without Compose.
 *
 * Inspired by the commit decision in Vivi's `AppleMiniPlayer` (GPL-3.0; see docs/SOURCE_MANIFEST.md).
 * Vivi uses a sigmoid distance threshold. This code uses a fixed 25% distance and a velocity taken from
 * the drag gesture, and a swipe that cannot move (no next or previous item) never commits. No code is copied.
 *
 * Sign convention: a negative [offsetPx] means the content was dragged left, which means "next".
 */
object MiniPlayerSwipe {

    /** Fraction of the bar's width a drag must cover to commit without a fling. */
    const val DISTANCE_FRACTION: Float = 0.25f

    fun decide(
        offsetPx: Float,
        velocityPxPerSecond: Float,
        widthPx: Float,
        canSkipNext: Boolean,
        canSkipPrevious: Boolean,
        velocityThresholdPxPerSecond: Float,
    ): SwipeOutcome {
        if (widthPx <= 0f || offsetPx == 0f) return SwipeOutcome.NONE
        val farEnough = abs(offsetPx) >= widthPx * DISTANCE_FRACTION
        return when {
            offsetPx < 0f && canSkipNext &&
                (farEnough || velocityPxPerSecond <= -velocityThresholdPxPerSecond) -> SwipeOutcome.NEXT
            offsetPx > 0f && canSkipPrevious &&
                (farEnough || velocityPxPerSecond >= velocityThresholdPxPerSecond) -> SwipeOutcome.PREVIOUS
            else -> SwipeOutcome.NONE
        }
    }

    /**
     * Movement applied to the bar for one drag step. When the step would move towards a side with
     * nothing to skip to, it is damped, so the bar gives a little and springs back.
     */
    fun dampedStep(delta: Float, currentOffsetPx: Float, canSkipNext: Boolean, canSkipPrevious: Boolean): Float {
        val target = currentOffsetPx + delta
        val allowed = if (target < 0f) canSkipNext else canSkipPrevious
        return if (allowed) delta else delta * RESISTANCE
    }

    private const val RESISTANCE: Float = 0.3f
}
