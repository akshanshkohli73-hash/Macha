package com.luna.core.designsystem.components

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArtworkTintPolicyTest {

    private val surfaceDark = Color(0xFF1C1B1F)
    private val surfaceLight = Color(0xFFFFFBFE)

    @Test
    fun vibrantIsPreferredThenDominantThenMuted() {
        assertEquals(1, ArtworkTintPolicy.chooseSource(ArtworkSwatches(vibrant = 1, dominant = 2, muted = 3)))
        assertEquals(2, ArtworkTintPolicy.chooseSource(ArtworkSwatches(vibrant = null, dominant = 2, muted = 3)))
        assertEquals(3, ArtworkTintPolicy.chooseSource(ArtworkSwatches(vibrant = null, dominant = null, muted = 3)))
        assertNull(ArtworkTintPolicy.chooseSource(ArtworkSwatches(null, null, null)))
    }

    @Test
    fun noSwatchesMeansNoTint() {
        assertNull(ArtworkTintPolicy.tintFor(ArtworkSwatches(null, null, null), surfaceDark, dark = true))
    }

    @Test
    fun tintIsRestrainedNotTheRawArtworkColour() {
        val pureRed = 0xFFFF0000.toInt()
        val tint = (ArtworkTintPolicy.tintFor(ArtworkSwatches(pureRed, null, null), surfaceDark, dark = true))!!
        // The accent must stay close to the surface: the artwork is a small share of it.
        assertTrue("accent red channel should be well below pure red", tint.accent.red < 0.7f)
        assertTrue("accent should still carry some of the hue", tint.accent.red > surfaceDark.red)
        // The base is darker in weight than the accent.
        assertTrue(tint.base.red <= tint.accent.red)
    }

    @Test
    fun lightThemeUsesLessColourThanDark() {
        val green = 0xFF00AA00.toInt()
        val dark = (ArtworkTintPolicy.tintFor(ArtworkSwatches(green, null, null), surfaceDark, true))!!
        val light = (ArtworkTintPolicy.tintFor(ArtworkSwatches(green, null, null), surfaceLight, false))!!
        assertTrue(ArtworkTintPolicy.ACCENT_WEIGHT_LIGHT < ArtworkTintPolicy.ACCENT_WEIGHT_DARK)
        assertTrue(light.accent.alpha == 1f && dark.accent.alpha == 1f)
    }

    @Test
    fun layerAlphaIsLowerInLightTheme() {
        assertTrue(ArtworkTintPolicy.layerAlpha(dark = false) < ArtworkTintPolicy.layerAlpha(dark = true))
    }
}
