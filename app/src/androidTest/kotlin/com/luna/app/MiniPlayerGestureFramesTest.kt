package com.luna.app

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.luna.core.designsystem.components.LunaMiniPlayer
import com.luna.core.designsystem.components.LunaMiniPlayerTestTag
import com.luna.core.designsystem.glass.GlassTierPolicy
import com.luna.core.designsystem.glass.LocalGlassTier
import com.luna.core.designsystem.glass.LocalHazeState
import com.luna.core.designsystem.theme.LunaTheme
import com.luna.core.designsystem.theme.LunaThemeConfig
import dev.chrisbanes.haze.HazeState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.atomic.AtomicInteger

/**
 * Frame sequence for the swipe: rest, held mid-drag, released (spring starting), and settled.
 * Each frame is a full-device capture. Callbacks are counted, so the release must also commit one
 * "next" and leave the bar at rest. Playback is not involved; the playback path is covered by
 * MiniPlayerDeviceTest.
 */
@RunWith(AndroidJUnit4::class)
class MiniPlayerGestureFramesTest {

    @get:Rule
    val rule = createComposeRule()

    private val tier = GlassTierPolicy.tierFor(Build.VERSION.SDK_INT, reduceTransparency = false)
    private val nextCalls = AtomicInteger(0)
    private val previousCalls = AtomicInteger(0)

    @Test
    fun swipeFrames() {
        val hazeState = HazeState()
        val sdk = Build.VERSION.SDK_INT
        rule.setContent {
            LunaTheme(config = LunaThemeConfig(darkTheme = true, useDynamicColor = false)) {
                CompositionLocalProvider(LocalGlassTier provides tier, LocalHazeState provides hazeState) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                    ) {
                        // The haze source and the glass bar must be siblings: Haze rejects a
                        // hazeChild that is a descendant of a haze source.
                        SceneBands(hazeState)
                        LunaMiniPlayer(
                            title = "Swipe test track",
                            artist = "Luna",
                            artwork = DeviceTestSupport.testArtworkUri(),
                            isPlaying = true,
                            progress = 0.4f,
                            canSkipPrevious = true,
                            canSkipNext = true,
                            onPlayPause = {},
                            onPrevious = { previousCalls.incrementAndGet() },
                            onNext = { nextCalls.incrementAndGet() },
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
        Thread.sleep(900L) // artwork tint decode and cross-fade, as in the glass test
        rule.waitForIdle()

        DeviceTestSupport.screenshot("swipe-api$sdk-1-rest")

        // One gesture, so the pointer stays down across the held frame: down, move 30% of the bar
        // to the left, pause so the main thread draws, capture, then release. Releasing commits one
        // "next", and the bar springs back to rest.
        rule.onNodeWithTag(LunaMiniPlayerTestTag).performTouchInput {
            down(center)
            moveBy(Offset(-width * 0.30f, 0f))
            Thread.sleep(250L)
            DeviceTestSupport.screenshot("swipe-api$sdk-2-drag-held")
            up()
        }
        rule.waitForIdle()
        DeviceTestSupport.screenshot("swipe-api$sdk-3-release")

        Thread.sleep(800L) // spring settle
        rule.waitForIdle()
        DeviceTestSupport.screenshot("swipe-api$sdk-4-settled")

        assertEquals("a drag past the threshold must commit exactly one next", 1, nextCalls.get())
        assertEquals("no previous should be requested", 0, previousCalls.get())
    }
}
