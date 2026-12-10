package com.luna.app

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.luna.core.designsystem.components.ArtworkPaletteLoader
import com.luna.core.designsystem.components.LunaMiniPlayer
import com.luna.core.designsystem.components.LunaMiniPlayerTestTag
import com.luna.core.designsystem.glass.GlassTier
import com.luna.core.designsystem.glass.GlassTierPolicy
import com.luna.core.designsystem.glass.LocalGlassTier
import com.luna.core.designsystem.glass.LocalHazeState
import com.luna.core.designsystem.theme.LunaTheme
import com.luna.core.designsystem.theme.LunaThemeConfig
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Glass over real content. The scene is the same on every API level: 24 full-height bands that
 * alternate a deep teal and a warm amber, each with a line of text. The bar sits at the bottom, so
 * the text runs directly behind it. Without content there, the blur has nothing to act on, which
 * is why the earlier version proved nothing.
 *
 * Screenshots: `glass-<tier>-dark`, `glass-<tier>-light`, `glass-opaque-dark` (reference) and
 * `mini-artwork-<tier>-dark` (the bar with artwork, so the palette tint shows).
 *
 * These are still emulator captures. A person has to look at them. The test asserts only that the
 * bar is displayed and that the scene rendered.
 */
@RunWith(AndroidJUnit4::class)
class GlassSurfaceScreenshotTest {

    @get:Rule
    val rule = createComposeRule()

    private val currentTier = GlassTierPolicy.tierFor(Build.VERSION.SDK_INT, reduceTransparency = false)
    private val tierName = currentTier.name.lowercase()

    @Test
    fun currentTierDark() = render(currentTier, dark = true, artwork = null, name = "glass-$tierName-dark")

    @Test
    fun currentTierLight() = render(currentTier, dark = false, artwork = null, name = "glass-$tierName-light")

    @Test
    fun opaqueComparisonDark() = render(GlassTier.OPAQUE, dark = true, artwork = null, name = "glass-opaque-dark")

    @Test
    fun artworkTintedBarDark() {
        val uri = DeviceTestSupport.testArtworkUri()
        // Decode first so the tint is in the cache before the frame is taken.
        runBlocking { ArtworkPaletteLoader.swatches(DeviceTestSupport.context, uri) }
        render(currentTier, dark = true, artwork = uri, name = "mini-artwork-$tierName-dark")
    }

    private fun render(tier: GlassTier, dark: Boolean, artwork: String?, name: String) {
        val hazeState = HazeState()
        rule.setContent {
            LunaTheme(config = LunaThemeConfig(darkTheme = dark, useDynamicColor = false)) {
                CompositionLocalProvider(
                    LocalGlassTier provides tier,
                    LocalHazeState provides hazeState,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                    ) {
                        SceneBands(hazeState)
                        LunaMiniPlayer(
                            title = "Glass test track",
                            artist = "Luna",
                            artwork = artwork,
                            isPlaying = true,
                            progress = 0.4f,
                            canSkipPrevious = true,
                            canSkipNext = true,
                            onPlayPause = {},
                            onPrevious = {},
                            onNext = {},
                            tier = tier,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(12.dp),
                        )
                    }
                }
            }
        }
        rule.waitForIdle()
        // The artwork tint is decoded off the main thread and then cross-fades over 450 ms. Compose
        // cannot see that work, so wait for it explicitly. Harmless when there is no artwork.
        Thread.sleep(if (artwork != null) 900L else 200L)
        rule.waitForIdle()
        rule.onNodeWithTag(LunaMiniPlayerTestTag).assertIsDisplayed()
        DeviceTestSupport.screenshot("$name-api${Build.VERSION.SDK_INT}")
    }
}

/** The fixed scene. Colours are literal, not themed, so every run and API level looks the same. */
@androidx.compose.runtime.Composable
internal fun SceneBands(hazeState: HazeState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .haze(hazeState),
    ) {
        repeat(SCENE_BANDS) { i ->
            val teal = i % 2 == 0
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(if (teal) Color(0xFF1F4E5F) else Color(0xFFE9A93B))
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = "Lyric line ${i + 1}: the quick brown fox",
                    color = if (teal) Color.White else Color(0xFF14110A),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Start,
                )
            }
        }
    }
}

private const val SCENE_BANDS = 24
