package com.luna.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.luna.core.designsystem.components.ArtworkSwatches
import com.luna.core.designsystem.glass.Contrast
import com.luna.core.domain.model.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemePolicyTest {

    private val vivid = ArtworkSwatches(vibrant = 0xFFE0304A.toInt(), dominant = 0xFF202020.toInt(), muted = null)
    private val veryDark = ArtworkSwatches(vibrant = 0xFF0A0A40.toInt(), dominant = 0xFF0A0A40.toInt(), muted = null)
    private val noColour = ArtworkSwatches(vibrant = null, dominant = null, muted = null)

    private fun assertReadable(label: String, fg: Color, bg: Color) {
        val ratio = Contrast.ratio(fg, bg)
        assertTrue("$label = %.2f, need >= ${Contrast.AA_NORMAL_TEXT}".format(ratio), ratio >= Contrast.AA_NORMAL_TEXT)
    }

    // --- Default and manual modes -------------------------------------------------------------

    @Test
    fun `macha dark is the scheme for the default mode`() {
        val scheme = ThemePolicy.resolve(ThemeMode.MACHA_DARK, artwork = null)
        assertEquals(LunaDarkScheme.surface, scheme.surface)
        assertEquals(LunaDarkScheme.primary, scheme.primary)
        assertNotEquals(Color.Black, scheme.surface)
    }

    @Test
    fun `amoled uses true black background and surfaces (AC-V-05)`() {
        val scheme = ThemePolicy.resolve(ThemeMode.AMOLED_BLACK, artwork = null)
        assertEquals(Color.Black, scheme.background)
        assertEquals(Color.Black, scheme.surface)
        assertEquals(Color.Black, scheme.surfaceContainerLowest)
    }

    @Test
    fun `amoled keeps text readable on black and on every container tone (AC-V-06)`() {
        assertAmoledText(ThemePolicy.resolve(ThemeMode.AMOLED_BLACK, artwork = null))
    }

    @Test
    fun `amoled keeps the Macha accent and text colours`() {
        val scheme = ThemePolicy.resolve(ThemeMode.AMOLED_BLACK, artwork = null)
        assertEquals(LunaDarkScheme.primary, scheme.primary)
        assertEquals(LunaDarkScheme.onSurface, scheme.onSurface)
        assertEquals(LunaDarkScheme.onSurfaceVariant, scheme.onSurfaceVariant)
    }

    private fun assertAmoledText(scheme: ColorScheme) {
        val surfaces = listOf(
            "surface" to scheme.surface,
            "surfaceContainer" to scheme.surfaceContainer,
            "surfaceContainerHigh" to scheme.surfaceContainerHigh,
        )
        for ((name, bg) in surfaces) {
            assertReadable("onSurface on $name", scheme.onSurface, bg)
            assertReadable("onSurfaceVariant on $name", scheme.onSurfaceVariant, bg)
        }
    }

    // --- Precedence: manual choice always wins over artwork ------------------------------------

    @Test
    fun `manual macha dark ignores artwork even when a palette is present`() {
        val withArt = ThemePolicy.resolve(ThemeMode.MACHA_DARK, artwork = vivid)
        val without = ThemePolicy.resolve(ThemeMode.MACHA_DARK, artwork = null)
        assertEquals(without.primary, withArt.primary)
        assertEquals(without.surface, withArt.surface)
    }

    @Test
    fun `manual amoled ignores artwork even when a palette is present`() {
        val withArt = ThemePolicy.resolve(ThemeMode.AMOLED_BLACK, artwork = vivid)
        assertEquals(Color.Black, withArt.surface)
        assertEquals(LunaDarkScheme.primary, withArt.primary)
    }

    // --- Artwork mode and its fallbacks (AC-V-04) -----------------------------------------------

    @Test
    fun `artwork mode with no artwork falls back to macha dark`() {
        assertEquals(LunaDarkScheme, ThemePolicy.resolve(ThemeMode.ARTWORK, artwork = null))
    }

    @Test
    fun `artwork mode with no usable colour falls back to macha dark`() {
        assertEquals(LunaDarkScheme, ThemePolicy.resolve(ThemeMode.ARTWORK, artwork = noColour))
    }

    @Test
    fun `artwork mode uses the artwork accent when it is readable`() {
        val accent = ThemePolicy.readableAccent(vivid)
        assertNotNull(accent)
        val scheme = ThemePolicy.resolve(ThemeMode.ARTWORK, artwork = vivid)
        assertEquals(accent, scheme.primary)
        assertNotEquals(LunaDarkScheme.primary, scheme.primary)
    }

    @Test
    fun `a very dark artwork colour is lightened until it is readable`() {
        val accent = ThemePolicy.readableAccent(veryDark)
        assertNotNull("dark artwork should be made readable, not dropped", accent)
        assertReadable("lightened accent on surface", accent!!, LunaDarkScheme.surface)
        assertEquals(accent, ThemePolicy.resolve(ThemeMode.ARTWORK, veryDark).primary)
    }

    @Test
    fun `artwork scheme keeps every text pair it creates readable`() {
        val scheme = ThemePolicy.resolve(ThemeMode.ARTWORK, artwork = vivid)
        assertReadable("onPrimary on primary", scheme.onPrimary, scheme.primary)
        assertReadable("onPrimaryContainer on primaryContainer", scheme.onPrimaryContainer, scheme.primaryContainer)
        assertReadable("primary on surface", scheme.primary, scheme.surface)
        assertAmoledText(scheme)
    }

    @Test
    fun `readableAccent is null without a swatch`() {
        assertNull(ThemePolicy.readableAccent(null))
        assertNull(ThemePolicy.readableAccent(noColour))
    }

    // --- Light is a preview override only, and dynamic colour cannot be selected ----------------

    @Test
    fun `light scheme is returned only for the explicit preview override`() {
        assertEquals(LunaLightScheme, ThemePolicy.resolve(ThemeMode.MACHA_DARK, artwork = null, dark = false))
    }

    @Test
    fun `theme config has no dynamic colour input`() {
        val fields = LunaThemeConfig::class.java.declaredFields.map { it.name }
        assertTrue("fields were $fields", fields.none { it.contains("dynamic", ignoreCase = true) })
        assertTrue(fields.contains("themeMode"))
    }

    @Test
    fun `the config default is the Macha dark mode`() {
        assertEquals(ThemeMode.MACHA_DARK, LunaThemeConfig().themeMode)
    }
}
