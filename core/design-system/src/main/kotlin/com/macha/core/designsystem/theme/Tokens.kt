package com.macha.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Macha spacing scale (dp). Baseline grid 4 dp. See docs/DESIGN_SYSTEM.md §4. */
@Immutable
data class MachaSpacing(
    val xs: Dp = 4.dp,
    val s: Dp = 8.dp,
    val m: Dp = 12.dp,
    val l: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val xxxl: Dp = 48.dp,
)

/** Density applied from user settings: scales list rows, paddings and touch targets. */
enum class UiDensity(val scale: Float) { COMFORTABLE(1f), COMPACT(0.85f), SPACIOUS(1.15f) }

val LocalMachaSpacing = staticCompositionLocalOf { MachaSpacing() }

/** Corner radii. Only these three values are used across the app (docs §5). */
object MachaRadius {
    val Sm: Dp = 12.dp
    val Md: Dp = 16.dp
    val Lg: Dp = 24.dp
}

val MachaShapes = Shapes(
    extraSmall = RoundedCornerShape(MachaRadius.Sm),
    small = RoundedCornerShape(MachaRadius.Sm),
    medium = RoundedCornerShape(MachaRadius.Md),
    large = RoundedCornerShape(MachaRadius.Lg),
    extraLarge = RoundedCornerShape(MachaRadius.Lg),
)

/** Motion durations (ms). Keep ≤ 320 ms per docs §7. */
object MachaMotion {
    const val SCREEN_MS = 300
    const val REVEAL_STAGGER_MS = 40
    const val LYRIC_ADVANCE_MS = 280
}
