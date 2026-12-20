package com.luna.core.designsystem

import android.graphics.Bitmap
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.luna.core.designsystem.components.ArtworkPaletteLoader
import com.luna.core.designsystem.components.ArtworkSwatches
import com.luna.core.designsystem.components.rememberArtworkSwatches
import com.luna.core.designsystem.theme.LunaDarkScheme
import com.luna.core.designsystem.theme.LunaTheme
import com.luna.core.designsystem.theme.LunaThemeConfig
import com.luna.core.designsystem.theme.ThemePolicy
import com.luna.core.domain.model.ThemeMode
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.io.FileOutputStream

/**
 * ARTWORK mode with a deterministic artwork fixture. The PNG is generated inside the test (a solid
 * colour), written to the app cache, and decoded by the real [ArtworkPaletteLoader]. No library track,
 * external network or bundled binary is used.
 */
class ArtworkThemeDeviceTest {

    @get:Rule
    val rule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    /** A solid-colour artwork file. Its URI is a file:// string, as MediaStore artwork is a content:// string. */
    private fun fixtureUri(argb: Int, name: String): String {
        val bitmap = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(argb)
        val file = File(context.cacheDir, "theme-fixture-$name.png")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        return android.net.Uri.fromFile(file).toString()
    }

    private fun swatchesFor(uri: String): ArtworkSwatches = runBlocking {
        ArtworkPaletteLoader.swatches(context, uri)
    } ?: error("the loader could not decode the fixture $uri")

    private val vividArgb = 0xFFE0304A.toInt()

    @Test
    fun loaderDecodesTheFixtureAndThePolicyBuildsAnArtworkScheme() {
        val swatches = swatchesFor(fixtureUri(vividArgb, "vivid"))
        val accent = ThemePolicy.readableAccent(swatches)
        assertNotNull("a solid colour must yield a readable accent", accent)

        val scheme = ThemePolicy.resolve(ThemeMode.ARTWORK, swatches)
        assertEquals(accent, scheme.primary)
        assertNotEquals(LunaDarkScheme.primary, scheme.primary)
    }

    @Test
    fun artworkPaletteIsSuppliedToTheThemeAndSetsThePrimaryColour() {
        val uri = fixtureUri(vividArgb, "vivid")
        val expected = ThemePolicy.readableAccent(swatchesFor(uri))
        assertNotNull(expected)
        val observed = mutableStateOf<Color?>(null)

        rule.setContent {
            val swatches = rememberArtworkSwatches(uri)
            LunaTheme(config = LunaThemeConfig(themeMode = ThemeMode.ARTWORK), artwork = swatches) {
                val primary = MaterialTheme.colorScheme.primary
                LaunchedEffect(primary) { observed.value = primary }
            }
        }
        rule.waitUntil(timeoutMillis = 10_000) { observed.value == expected }
        assertEquals(expected, observed.value)
    }

    @Test
    fun withoutArtworkTheArtworkModeFallsBackToMachaDark() {
        val observed = mutableStateOf<Color?>(null)
        rule.setContent {
            val swatches = rememberArtworkSwatches(null)
            LunaTheme(config = LunaThemeConfig(themeMode = ThemeMode.ARTWORK), artwork = swatches) {
                val primary = MaterialTheme.colorScheme.primary
                LaunchedEffect(primary) { observed.value = primary }
            }
        }
        rule.waitUntil(timeoutMillis = 10_000) { observed.value != null }
        assertEquals(LunaDarkScheme.primary, observed.value)
    }

    @Test
    fun manualMachaDarkIgnoresArtworkEvenWhenThePaletteLoads() {
        val uri = fixtureUri(vividArgb, "vivid")
        val swatches = swatchesFor(uri)
        val observed = mutableStateOf<Color?>(null)
        rule.setContent {
            LunaTheme(config = LunaThemeConfig(themeMode = ThemeMode.MACHA_DARK), artwork = swatches) {
                val primary = MaterialTheme.colorScheme.primary
                LaunchedEffect(primary) { observed.value = primary }
            }
        }
        rule.waitUntil(timeoutMillis = 10_000) { observed.value != null }
        assertEquals(LunaDarkScheme.primary, observed.value)
    }
}
