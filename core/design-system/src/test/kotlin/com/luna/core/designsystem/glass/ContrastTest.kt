package com.luna.core.designsystem.glass

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.luna.core.designsystem.theme.LunaDarkScheme
import com.luna.core.designsystem.theme.LunaLightScheme
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Text on the opaque tonal body of a glass surface must meet WCAG AA. The body is a gradient from
 * surfaceContainerHigh to surfaceContainer, so both ends are checked. Blur-tier bodies are
 * translucent and cannot be checked this way; they are verified on device (docs/GLASS_RENDERING.md).
 */
class ContrastTest {

    private fun assertAaOn(name: String, scheme: ColorScheme) {
        val pairs = listOf(
            "onSurface on surfaceContainerHigh" to (scheme.onSurface to scheme.surfaceContainerHigh),
            "onSurface on surfaceContainer" to (scheme.onSurface to scheme.surfaceContainer),
            "onSurfaceVariant on surfaceContainerHigh" to (scheme.onSurfaceVariant to scheme.surfaceContainerHigh),
            "onSurfaceVariant on surfaceContainer" to (scheme.onSurfaceVariant to scheme.surfaceContainer),
        )
        for ((label, pair) in pairs) {
            val ratio = Contrast.ratio(pair.first, pair.second)
            assertTrue("$name $label = %.2f, need >= ${Contrast.AA_NORMAL_TEXT}".format(ratio), ratio >= Contrast.AA_NORMAL_TEXT)
        }
    }

    @Test
    fun `dark scheme glass body text meets AA`() = assertAaOn("dark", LunaDarkScheme)

    @Test
    fun `light scheme glass body text meets AA`() = assertAaOn("light", LunaLightScheme)

    @Test
    fun `contrast of black on white is 21`() {
        val ratio = Contrast.ratio(Color.Black, Color.White)
        assertTrue("was $ratio", ratio > 20.9 && ratio < 21.1)
    }
}
