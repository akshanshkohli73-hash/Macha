package com.luna.app

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Renders the glass mini player over lyric-like content, for each tier, and saves a full-window
 * screenshot per run. The tier for "current" is what this device's API level gets. These are visual
 * evidence on the emulator, not an automated look check: a human reads the PNGs.
 */
@RunWith(AndroidJUnit4::class)
class GlassSurfaceScreenshotTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val currentTier = GlassTierPolicy.tierFor(Build.VERSION.SDK_INT, reduceTransparency = false)

    @Test
    fun currentTierDark() = render(currentTier, dark = true, name = "glass-${currentTier.name.lowercase()}-dark")

    @Test
    fun currentTierLight() = render(currentTier, dark = false, name = "glass-${currentTier.name.lowercase()}-light")

    @Test
    fun opaqueComparisonDark() = render(GlassTier.OPAQUE, dark = true, name = "glass-opaque-dark")

    private fun render(tier: GlassTier, dark: Boolean, name: String) {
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
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp)
                                .haze(hazeState),
                        ) {
                            repeat(24) { i ->
                                Text(
                                    text = "Lyric line ${i + 1}: the quick brown fox",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                        LunaMiniPlayer(
                            title = "Glass test track",
                            artist = "Luna",
                            artwork = null,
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
        rule.onNodeWithTag(LunaMiniPlayerTestTag).assertIsDisplayed()
        DeviceTestSupport.screenshot("$name-api${Build.VERSION.SDK_INT}")
    }
}
