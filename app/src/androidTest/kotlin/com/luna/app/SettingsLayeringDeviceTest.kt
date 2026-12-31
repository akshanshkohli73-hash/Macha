package com.luna.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.luna.core.common.result.LunaResult
import com.luna.core.designsystem.components.LunaMiniPlayerTestTag
import com.luna.core.domain.model.Song
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import android.os.Build
import androidx.compose.ui.test.onAllNodesWithTag

/**
 * Layering of Settings over the mini player. The app keeps the mini player composed under Settings, and
 * Settings is a full-screen overlay. The check is pixel based: a point inside the mini player's top edge
 * must have the same colour as an empty point of the Settings page, which is only true when Settings is
 * painted over the mini player. A screenshot is saved for review. Occlusion is inferred from pixels, not
 * read from the window stack.
 */
@RunWith(AndroidJUnit4::class)
class SettingsLayeringDeviceTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val context = DeviceTestSupport.context
    private val entry get() = EntryPointAccessors.fromApplication(context, LunaEntryPoint::class.java)
    private val playback get() = entry.playbackConnection()
    private val sdk = Build.VERSION.SDK_INT
    private lateinit var tones: List<Song>

    companion object {
        private const val SETTLE_MS = 2500L

        @JvmStatic
        @BeforeClass
        fun grantAccess() = DeviceTestSupport.grantAppPermissions()
    }

    @Before
    fun seedTones() {
        tones = runBlocking {
            DeviceTestSupport.awaitToneFilesInMediaStore(expected = 2)
            val scanned = entry.mediaStoreScanner().scan()
            assertTrue("scan: $scanned", scanned is LunaResult.Success)
            entry.libraryRepository().songs().first()
        }.filter { it.title.startsWith(DeviceTestSupport.TONE_PREFIX) }.sortedBy { it.title }
        assertEquals(2, tones.size)
    }

    @Test
    fun settingsIsPaintedOverTheMiniPlayer() {
        onMain { playback.play(tones, 0) }
        rule.waitUntil(20_000) { playback.state.value.nowPlaying.isPlaying }
        rule.waitUntil(20_000) {
            rule.onAllNodesWithTag(LunaMiniPlayerTestTag).fetchSemanticsNodes().isNotEmpty()
        }

        rule.onNodeWithContentDescription("Settings").performClick()
        rule.onNodeWithText("Appearance").assertIsDisplayed()
        rule.waitForIdle()
        Thread.sleep(SETTLE_MS)

        val mini = rule.onNodeWithTag(LunaMiniPlayerTestTag).fetchSemanticsNode().boundsInRoot
        val x = mini.center.x.toInt()
        val inMini = DeviceTestSupport.pixelArgb(x, mini.top.toInt() + 3)
        // An empty part of the Settings page, above the mini player.
        val onSettings = DeviceTestSupport.pixelArgb(x, (mini.top - 120f).toInt())
        DeviceTestSupport.screenshot("settings-over-miniplayer-api$sdk")

        assertEquals(
            "mini player edge should be painted by Settings (pixel match with the Settings page)",
            onSettings,
            inMini,
        )
    }

    private fun <T> onMain(block: () -> T): T {
        var outcome: Result<T>? = null
        DeviceTestSupport.instrumentation.runOnMainSync { outcome = runCatching { block() } }
        return outcome!!.getOrThrow()
    }
}
