package com.luna.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.luna.core.designsystem.components.ArtworkSwatches
import com.luna.core.designsystem.components.ArtworkTintPolicy
import com.luna.core.designsystem.glass.Contrast
import com.luna.core.domain.model.ThemeMode

/**
 * Chooses the colour scheme for a theme mode. Pure, so the precedence and fallback rules can be
 * unit-tested on the JVM (decision D-V1, freeze §4.1).
 *
 * Precedence, in order:
 * 1. A manual mode (MACHA_DARK, AMOLED_BLACK) is always applied. Artwork is ignored.
 * 2. ARTWORK uses an accent from the current artwork, when one exists and is readable on the surface.
 * 3. Otherwise the Macha dark palette is used. Android system dynamic colour is never an input.
 *
 * Light is returned only when [dark] is false. That is a preview and test override. Light is not
 * offered to users in V1.
 */
object ThemePolicy {

    fun resolve(mode: ThemeMode, artwork: ArtworkSwatches?, dark: Boolean = true): ColorScheme {
        if (!dark) return LunaLightScheme
        return when (mode) {
            ThemeMode.MACHA_DARK -> LunaDarkScheme
            ThemeMode.AMOLED_BLACK -> LunaBlackScheme
            ThemeMode.ARTWORK -> artworkScheme(artwork) ?: LunaDarkScheme
        }
    }

    /**
     * The artwork colour to use as the accent, lightened in small steps until it reaches the WCAG AA
     * text threshold against the dark surface. Null when there is no colour, or none can be made
     * readable. The caller then falls back to Macha.
     */
    fun readableAccent(swatches: ArtworkSwatches?): Color? {
        val argb = swatches?.let { ArtworkTintPolicy.chooseSource(it) } ?: return null
        val source = Color(argb)
        val surface = LunaDarkScheme.surface
        for (step in 0..MAX_LIGHTEN_STEPS) {
            val candidate = lerp(source, Color.White, step * LIGHTEN_STEP)
            if (Contrast.ratio(candidate, surface) >= Contrast.AA_NORMAL_TEXT) return candidate
        }
        return null
    }

    private fun artworkScheme(swatches: ArtworkSwatches?): ColorScheme? {
        val accent = readableAccent(swatches) ?: return null
        val base = LunaDarkScheme

        val onAccent = if (Contrast.ratio(Color.Black, accent) >= Contrast.ratio(Color.White, accent)) {
            Color.Black
        } else {
            Color.White
        }
        val container = lerp(base.surface, accent, CONTAINER_MIX)
        val onContainer = if (Contrast.ratio(base.onSurface, container) >= Contrast.ratio(Color.White, container)) {
            base.onSurface
        } else {
            Color.White
        }

        // Every text pair the accent creates must pass, or the whole scheme falls back to Macha.
        if (Contrast.ratio(onAccent, accent) < Contrast.AA_NORMAL_TEXT) return null
        if (Contrast.ratio(onContainer, container) < Contrast.AA_NORMAL_TEXT) return null

        return base.copy(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = container,
            onPrimaryContainer = onContainer,
        )
    }

    private const val LIGHTEN_STEP = 0.05f
    private const val MAX_LIGHTEN_STEPS = 20
    private const val CONTAINER_MIX = 0.30f
}
