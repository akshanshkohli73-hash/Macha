package com.luna.core.designsystem.glass

import androidx.compose.runtime.staticCompositionLocalOf
import dev.chrisbanes.haze.HazeState

/**
 * How a glass surface is drawn. Chosen once per app run by [GlassTierPolicy] and provided with
 * [LocalGlassTier]. Full specification: docs/GLASS_RENDERING.md.
 *
 * - [BLUR]: Haze `RenderEffect` blur over the content behind (API 31+) plus a tint.
 * - [TONAL]: no blur. A Haze scrim with a gradient mask, tonal layering, highlight rim and depth.
 *   This is the presentation on Android 10 and 11, where Haze 1.x does not blur.
 * - [OPAQUE]: solid tonal surface. Used when the user asks for less transparency.
 */
enum class GlassTier { BLUR, TONAL, OPAQUE }

object GlassTierPolicy {
    /** Haze 1.x draws a `RenderEffect` blur only from this API level (`RenderEffect.android.kt`). */
    const val BLUR_MIN_SDK: Int = 31

    /**
     * [reduceTransparency] is the user's preference. Luna has no such setting yet (Milestone G),
     * so callers pass `false` until it exists.
     */
    fun tierFor(sdkInt: Int, reduceTransparency: Boolean): GlassTier = when {
        reduceTransparency -> GlassTier.OPAQUE
        sdkInt >= BLUR_MIN_SDK -> GlassTier.BLUR
        else -> GlassTier.TONAL
    }
}

/**
 * Defaults to [GlassTier.TONAL]: the safe choice, with no blur, when nothing has provided a tier.
 */
val LocalGlassTier = staticCompositionLocalOf { GlassTier.TONAL }

/**
 * Haze source for the content that glass surfaces sit on. Provided by the app shell. When it is
 * null, glass surfaces draw their tonal body without a Haze scrim.
 */
val LocalHazeState = staticCompositionLocalOf<HazeState?> { null }
