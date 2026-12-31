package com.luna.app

import android.os.Build
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.luna.app.ui.ThemeViewModel
import com.luna.core.common.result.LunaResult
import com.luna.core.data.settings.ThemeSettingsStore
import com.luna.core.designsystem.components.LunaMiniPlayerTestTag
import com.luna.core.domain.model.Song
import com.luna.core.domain.model.ThemeMode
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * AC-V-07 for Now Playing. The real app is driven by its own playback commands: two generated tones are
 * queued, Now Playing is opened from the mini player, and the theme is changed on the same activity
 * instance while Now Playing stays open. No playback code is changed or stubbed.
 *
 * Verification is a left-edge pixel of the full-frame capture. Now Playing paints the theme background
 * there, so AMOLED must be pure black and Macha dark must not be. A screenshot is saved for each state.
 */
@RunWith(AndroidJUnit4::class)
class NowPlayingThemeDeviceTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val context = DeviceTestSupport.context
    private val store = ThemeSettingsStore(context)
    private val entry get() = EntryPointAccessors.fromApplication(context, LunaEntryPoint::class.java)
    private val playback get() = entry.playbackConnection()
    private val sdk = Build.VERSION.SDK_INT
    private lateinit var tones: List<Song>

    companion object {
        private const val BLACK = 0xFF000000.toInt()

        /** Settle time for the theme cross-over. Screenshot and pixel check only. */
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

    @After
    fun restoreDefault() = runBlocking { store.writeMode(ThemeMode.MACHA_DARK) }

    @Test
    fun changingTheThemeWhileNowPlayingIsOpenRepaintsItWithoutRestart() {
        runBlocking { store.writeMode(ThemeMode.MACHA_DARK) }
        onMain { playback.play(tones, 0) }
        rule.waitUntil(20_000) { playback.state.value.nowPlaying.isPlaying }
        rule.waitUntil(20_000) {
            rule.onAllNodesWithTag(LunaMiniPlayerTestTag).fetchSemanticsNodes().isNotEmpty()
        }

        rule.onNodeWithTag(LunaMiniPlayerTestTag).performClick()
        rule.onNodeWithContentDescription("Close Now Playing").assertIsDisplayed()
        Thread.sleep(SETTLE_MS)
        assertNotEquals("Now Playing, Macha dark: background must not be black", BLACK, DeviceTestSupport.edgePixelArgb())
        DeviceTestSupport.screenshot("nowplaying-theme-1-macha-api$sdk")

        onMain { viewModelOf(rule.activity).setMode(ThemeMode.AMOLED_BLACK) }
        Thread.sleep(SETTLE_MS)
        // Captured before the check, so a failing run still leaves the screen as it was painted.
        DeviceTestSupport.screenshot("nowplaying-theme-2-amoled-api$sdk")
        assertEquals("Now Playing, AMOLED: background must be black", BLACK, DeviceTestSupport.edgePixelArgb())
        rule.onNodeWithContentDescription("Close Now Playing").assertIsDisplayed()

        onMain { viewModelOf(rule.activity).setMode(ThemeMode.MACHA_DARK) }
        Thread.sleep(SETTLE_MS)
        assertNotEquals("Now Playing, back to Macha dark", BLACK, DeviceTestSupport.edgePixelArgb())
        DeviceTestSupport.screenshot("nowplaying-theme-3-macha-again-api$sdk")

        assertEquals(ThemeMode.MACHA_DARK, runBlocking { store.readMode() })
    }

    private fun viewModelOf(activity: MainActivity): ThemeViewModel =
        ViewModelProvider(activity, activity.defaultViewModelProviderFactory).get(ThemeViewModel::class.java)

    private fun <T> onMain(block: () -> T): T {
        var outcome: Result<T>? = null
        DeviceTestSupport.instrumentation.runOnMainSync { outcome = runCatching { block() } }
        return outcome!!.getOrThrow()
    }
}
