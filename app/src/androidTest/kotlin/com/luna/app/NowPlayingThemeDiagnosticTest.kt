package com.luna.app

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.luna.app.ui.NowPlayingTestTag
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * TEMPORARY DIAGNOSTIC for the AC-V-07 Now Playing AMOLED failure. It asserts nothing. It always fails on
 * purpose, so that its measurements appear in the CI annotation, and it does not stand as a test result.
 * It records: the Now Playing root bounds, the pixel grid in several states, a time series after the switch,
 * the Library pixel with Now Playing closed, and a fresh open of Now Playing in AMOLED.
 */
@RunWith(AndroidJUnit4::class)
class NowPlayingThemeDiagnosticTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val context = DeviceTestSupport.context
    private val store = ThemeSettingsStore(context)
    private val entry get() = EntryPointAccessors.fromApplication(context, LunaEntryPoint::class.java)
    private val playback get() = entry.playbackConnection()
    private lateinit var tones: List<Song>

    companion object {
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

    private fun vm(): ThemeViewModel = ViewModelProvider(rule.activity, rule.activity.defaultViewModelProviderFactory)
        .get(ThemeViewModel::class.java)

    /** One frame: size, edge and centre pixels at three heights. Returned as compact hex. */
    private fun frame(tag: String): String {
        val bmp = DeviceTestSupport.instrumentation.uiAutomation.takeScreenshot() ?: return "$tag:null"
        try {
            val w = bmp.width
            val h = bmp.height
            val xs = intArrayOf(2, w / 2, w - 3)
            val ys = intArrayOf(h / 10, h / 2, h * 9 / 10)
            val px = ys.joinToString("|") { y ->
                xs.joinToString(",") { x -> "%08X".format(bmp.getPixel(x, y)) }
            }
            return "$tag[${w}x$h]$px"
        } finally {
            bmp.recycle()
        }
    }

    private fun probe(): String {
        val node = rule.onNodeWithTag(NowPlayingTestTag).fetchSemanticsNode()
        val values = node.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription)
        return values?.joinToString(";") ?: "none"
    }

    private fun edge(): String {
        val bmp = DeviceTestSupport.instrumentation.uiAutomation.takeScreenshot() ?: return "null"
        try {
            return "%08X".format(bmp.getPixel(2, bmp.height / 2))
        } finally {
            bmp.recycle()
        }
    }

    @Test
    fun diagnose() {
        val out = StringBuilder()
        runBlocking { store.writeMode(ThemeMode.MACHA_DARK) }
        DeviceTestSupport.instrumentation.runOnMainSync { playback.play(tones, 0) }
        rule.waitUntil(20_000) { playback.state.value.nowPlaying.isPlaying }
        rule.waitUntil(20_000) {
            rule.onAllNodesWithTag(LunaMiniPlayerTestTag).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag(LunaMiniPlayerTestTag).performClick()
        rule.onNodeWithContentDescription("Close Now Playing").assertIsDisplayed()
        Thread.sleep(2500)

        val root = rule.onNodeWithTag(NowPlayingTestTag).fetchSemanticsNode().boundsInRoot
        out.append("root=${root.left.toInt()},${root.top.toInt()},${root.right.toInt()},${root.bottom.toInt()} ")
        out.append("mode0=${vm().mode.value} probe0=${probe()} ")
        out.append(frame("A-macha")).append(" ")

        DeviceTestSupport.instrumentation.runOnMainSync { vm().setMode(ThemeMode.AMOLED_BLACK) }
        // Time series after the switch, to separate a transition from a stable wrong colour.
        for (t in 0..5) {
            out.append("t${t * 500}:mode=${vm().mode.value?.name?.take(4)},edge=${edge()} ")
            Thread.sleep(500)
        }
        out.append(frame("B-amoled-settled")).append(" probeB=${probe()} ")
        // Does a forced redraw of the window change the pixel? Does waiting for Compose idle change it?
        rule.activity.runOnUiThread { rule.activity.window.decorView.invalidate() }
        Thread.sleep(1000)
        out.append("B2-afterInvalidate-edge=${edge()} ")
        rule.waitForIdle()
        Thread.sleep(500)
        out.append("B3-afterIdle-edge=${edge()} ")

        // Close Now Playing and look at the Library under it.
        rule.onNodeWithContentDescription("Close Now Playing").performClick()
        Thread.sleep(2500)
        out.append("C-library-edge=${edge()} ")

        // Reopen Now Playing in AMOLED, which is a fresh composition.
        rule.onNodeWithTag(LunaMiniPlayerTestTag).performClick()
        rule.onNodeWithContentDescription("Close Now Playing").assertIsDisplayed()
        Thread.sleep(2500)
        out.append(frame("D-reopen-amoled")).append(" probeD=${probe()} ")

        fail("DIAG $out")
    }

    private fun fail(message: String): Nothing = throw AssertionError(message)
}
