package com.luna.core.designsystem.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeChild

/** Blur radius used by the [GlassTier.BLUR] tier. Kept low: Liquid Glass should stay readable. */
private val BlurRadius = 18.dp

/**
 * A translucent, layered surface. What it draws depends on [tier]:
 *
 * - BLUR: Haze blur + tint over the content behind, then a tonal body and a highlight rim.
 * - TONAL: Haze scrim (no blur) shaped by a gradient mask, then a tonal body, rim and shadow.
 * - OPAQUE: tonal body only, no Haze call and no rim.
 *
 * [elevated] adds a soft shadow, for floating surfaces only (mini player, navigation).
 * The surface never sets its own text colour; callers use `MaterialTheme` roles.
 */
@Composable
fun LunaGlassSurface(
    shape: Shape,
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    tier: GlassTier = LocalGlassTier.current,
    hazeState: HazeState? = LocalHazeState.current,
    content: @Composable BoxScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.surface.luminance() < 0.5f

    val bodyTop = scheme.surfaceContainerHigh
    val bodyBottom = scheme.surfaceContainer
    // How opaque the tonal body is. BLUR is a tint over the blur, so it is more transparent.
    val bodyAlpha = when (tier) {
        GlassTier.BLUR -> 0.6f
        GlassTier.TONAL -> 0.92f
        GlassTier.OPAQUE -> 1f
    }
    val body = remember(bodyTop, bodyBottom, bodyAlpha) {
        Brush.verticalGradient(
            listOf(bodyTop.copy(alpha = bodyAlpha), bodyBottom.copy(alpha = bodyAlpha)),
        )
    }

    val rim = remember(isDark, scheme.outlineVariant) {
        // Light edge on dark surfaces. A faint darker edge on light ones, where white disappears.
        val base = if (isDark) Color.White else scheme.outlineVariant
        Brush.linearGradient(
            listOf(base.copy(alpha = if (isDark) 0.35f else 0.5f), base.copy(alpha = if (isDark) 0.04f else 0.1f)),
        )
    }

    val shadowElevation = when {
        !elevated || tier == GlassTier.OPAQUE -> 0.dp
        tier == GlassTier.BLUR -> 6.dp
        else -> 4.dp
    }

    val hazeModifier = if (tier == GlassTier.OPAQUE || hazeState == null) {
        Modifier
    } else {
        val style = remember(tier, bodyTop, scheme.surface, hazeState) {
            HazeStyle(
                // Haze requires an opaque base colour behind the blurred content (its blur path
                // throws without one). Surface is the scheme's opaque base.
                backgroundColor = scheme.surface,
                tints = if (tier == GlassTier.BLUR) listOf(HazeTint(bodyTop.copy(alpha = 0.5f))) else emptyList(),
                blurRadius = BlurRadius,
                // Used when Haze cannot blur (API < 31 or no hardware acceleration). It is the scrim.
                fallbackTint = HazeTint(bodyTop.copy(alpha = if (tier == GlassTier.BLUR) 0.85f else 0.9f)),
            )
        }
        val scrimMask = remember {
            // Mask colours are tinted by fallbackTint; only the alpha ramp matters here. Stronger at the
            // top, so the top edge reads as lit glass.
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 1f), Color.White.copy(alpha = 0.7f)))
        }
        Modifier.hazeChild(state = hazeState, style = style) {
            blurEnabled = tier == GlassTier.BLUR
            mask = if (tier == GlassTier.TONAL) scrimMask else null
        }
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = shadowElevation,
                shape = shape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.3f),
                spotColor = Color.Black.copy(alpha = 0.4f),
            )
            .clip(shape)
            .then(hazeModifier)
            .background(body)
            .then(if (tier == GlassTier.OPAQUE) Modifier else Modifier.border(1.dp, rim, shape)),
        content = content,
    )
}
