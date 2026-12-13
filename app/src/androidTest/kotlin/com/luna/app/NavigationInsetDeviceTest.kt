package com.luna.app

import android.content.ComponentName
import android.os.Build
import android.view.View
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.lifecycle.ViewModelProvider
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.UiDevice
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.luna.core.data.local.MusicDatabase
import com.luna.core.data.repository.LibraryRepositoryImpl
import com.luna.core.data.scan.MediaStoreScanner
import com.luna.core.designsystem.components.LunaMiniPlayerTestTag
import com.luna.core.domain.model.Song
import com.luna.core.playback.LunaPlaybackService
import com.luna.core.playback.MediaMapping
import com.luna.app.ui.LibraryViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit

/**
 * D2: the navigation mode must change the bottom inset the window really uses, and the layout must follow it.
 *
 * Root cause (established with NavModeDiagnosticTest, CI run 49098227902, evidence branch
 * ci-evidence/run-49098227902-api{29,30,34}, file screens/navdiag-api*.txt): writing the secure setting
 * navigation_mode does NOT change the bar in these emulator images; the inset stayed identical for 0 and 2 on
 * every API. Switching the navigation-bar interaction overlay does change it, immediately and without a recreate:
 *   API 29/30: three-button 126 px, gestural 42 px.   API 34: gestural 63 px, three-button 126 px.
 * So this test switches the overlay (com.android.internal.systemui.navbar.gestural / .threebutton) and restores
 * the original one afterwards.
 *
 * The test fails unless: the gesture bar is shorter than the three-button bar, the mini player moves with the bar,
 * and the library footer and the mini player sit above the bar with the expected gap in each mode.
 */
@RunWith(AndroidJUnit4::class)
class NavigationInsetDeviceTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val instrumentation = DeviceTestSupport.instrumentation
    private val context = DeviceTestSupport.context
    private val device get() = UiDevice.getInstance(instrumentation)
    private lateinit var db: MusicDatabase
    private lateinit var controller: MediaController
    private lateinit var tones: List<Song>

    private enum class NavStyle(val overlay: String, val label: String) {
        GESTURE("com.android.internal.systemui.navbar.gestural", "gesture"),
        THREE_BUTTON("com.android.internal.systemui.navbar.threebutton", "threebutton"),
    }

    companion object {

        @JvmStatic
        @BeforeClass
        fun grantAccess() = DeviceTestSupport.grantAppPermissions()
    }

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(context, MusicDatabase::class.java).build()
        runBlocking { MediaStoreScanner(context, db.songDao(), db.albumDao(), db.artistDao()).scan() }
        tones = runBlocking {
            LibraryRepositoryImpl(db.songDao(), db.albumDao(), db.artistDao(), db.playlistDao(), db.playHistoryDao())
                .songs().first()
        }.filter { it.title.startsWith(DeviceTestSupport.TONE_PREFIX) }.sortedBy { it.title }
        assumeTrue("two tone songs needed", tones.size == 2)
        controller = connect()
        instrumentation.runOnMainSync {
            controller.setMediaItems(tones.map(MediaMapping::toMediaItem), 0, 0L)
            controller.prepare()
            controller.play()
        }
    }

    @After
    fun tearDown() {
        instrumentation.runOnMainSync { if (::controller.isInitialized) controller.release() }
        if (::db.isInitialized) db.close()
    }

    @Test
    fun navigationModeChangesTheInsetTheWindowUsesAndTheLayoutFollowsIt() {
        val sdk = Build.VERSION.SDK_INT
        val original = navigationBarBottomPx()
        // The three-button bar is 48 dp; gesture bars are shorter. The original mode is restored by this size.
        val originalStyle = if (original >= 0.75f * 48f * density()) NavStyle.THREE_BUTTON else NavStyle.GESTURE
        val log = StringBuilder("sdk=$sdk originalInsetPx=$original originalStyle=${originalStyle.label}\n")
        try {
            val gesture = measureMode(NavStyle.GESTURE, log)
            val three = measureMode(NavStyle.THREE_BUTTON, log)
            DeviceTestSupport.writeText("nav-api$sdk-summary", log.toString())
            assertTrue(
                "the navigation bar must change size between the modes: gesture=${gesture.insetPx}px " +
                    "threebutton=${three.insetPx}px\n$log",
                gesture.insetPx != three.insetPx,
            )
            assertTrue(
                "a gesture bar must be shorter than the three-button bar: gesture=${gesture.insetPx}px " +
                    "threebutton=${three.insetPx}px",
                gesture.insetPx < three.insetPx,
            )
            assertTrue(
                "the mini player must move with the navigation bar: gesture bottom=${gesture.miniBottom} " +
                    "threebutton bottom=${three.miniBottom}",
                gesture.miniBottom != three.miniBottom,
            )
        } finally {
            restoreStyle(originalStyle, original, log)
            DeviceTestSupport.writeText("nav-api$sdk-summary", log.toString())
        }
    }

    private class Measurement(val insetPx: Float, val miniBottom: Float)

    private fun measureMode(style: NavStyle, log: StringBuilder): Measurement {
        val sdk = Build.VERSION.SDK_INT
        log.append("applying ${style.label} (${style.overlay}): ")
            .append(device.executeShellCommand("cmd overlay enable-exclusive --user 0 ${style.overlay}").trim())
            .append('\n')
        waitForStableNavInset()
        // Read the window's inset before the layout is measured, so both describe the same state.
        val navBottom = navigationBarBottomPx()

        // The same scan the library runs on first launch. Its result is the footer text.
        instrumentation.runOnMainSync {
            ViewModelProvider(rule.activity)[LibraryViewModel::class.java].scanDevice()
        }
        rule.waitUntil(TimeUnit.SECONDS.toMillis(20)) {
            rule.onAllNodesWithText("Found", substring = true).fetchSemanticsNodes().isNotEmpty() &&
                rule.onAllNodesWithTag(LunaMiniPlayerTestTag).fetchSemanticsNodes().isNotEmpty()
        }
        rule.waitForIdle()
        rule.onNodeWithText("Found", substring = true).assertIsDisplayed()
        rule.onNodeWithTag(LunaMiniPlayerTestTag).assertIsDisplayed()

        val footer = rule.onNodeWithText("Found", substring = true).fetchSemanticsNode().boundsInRoot
        val mini = rule.onNodeWithTag(LunaMiniPlayerTestTag).fetchSemanticsNode().boundsInRoot
        val rootHeight = rule.onRoot().fetchSemanticsNode().size.height.toFloat()

        val entry = listOf(
            "mode=${style.label} sdk=$sdk",
            "rootHeightPx=$rootHeight navigationBarBottomPx=$navBottom",
            "footer top=${footer.top} bottom=${footer.bottom}",
            "mini   top=${mini.top} bottom=${mini.bottom}",
            "gapFooterToMiniPx=${mini.top - footer.bottom}",
        ).joinToString("\n", postfix = "\n")
        log.append(entry)
        DeviceTestSupport.writeText("nav-api$sdk-${style.label}-measure", entry)
        DeviceTestSupport.screenshot("nav-api$sdk-${style.label}-footer")

        assertTrue("footer must not be covered by the mini player: $entry", footer.bottom <= mini.top)
        assertTrue("footer must be above the navigation bar: $entry", footer.bottom <= rootHeight - navBottom)
        assertTrue("mini player must be above the navigation bar: $entry", mini.bottom <= rootHeight - navBottom)
        assertTrue("footer must be on screen: $entry", footer.top >= 0f && footer.bottom > footer.top)
        // No unnecessary empty space: the gap is the footer's own bottom padding (16 dp), not a large void.
        val sixteenDp = 16f * density()
        assertTrue("gap between footer and mini player should be about 16 dp: $entry", mini.top - footer.bottom <= sixteenDp + 2f)
        return Measurement(navBottom, mini.bottom)
    }

    /** Puts the original overlay back and waits until the window reports the original inset again. */
    private fun restoreStyle(style: NavStyle, original: Float, log: StringBuilder) {
        log.append("restoring ${style.label}: ")
            .append(device.executeShellCommand("cmd overlay enable-exclusive --user 0 ${style.overlay}").trim())
            .append('\n')
        val deadline = System.currentTimeMillis() + 15_000
        while (System.currentTimeMillis() < deadline && navigationBarBottomPx() != original) Thread.sleep(200)
        log.append("restored inset=${navigationBarBottomPx()} original=$original\n")
    }

    private fun density(): Float = rule.activity.resources.displayMetrics.density

    /** Bottom navigation-bar inset in px, from the window's real insets. */
    private fun navigationBarBottomPx(): Float {
        var px = 0f
        instrumentation.runOnMainSync {
            val decor: View = rule.activity.window.decorView
            px = ViewCompat.getRootWindowInsets(decor)
                ?.getInsets(WindowInsetsCompat.Type.navigationBars())?.bottom?.toFloat() ?: 0f
        }
        return px
    }

    /** Waits until the bottom navigation inset has not changed for one second, bounded to 15 s. */
    private fun waitForStableNavInset() {
        val deadline = System.currentTimeMillis() + 15_000
        var last = navigationBarBottomPx()
        var stableSince = System.currentTimeMillis()
        while (System.currentTimeMillis() < deadline) {
            Thread.sleep(200)
            val now = navigationBarBottomPx()
            if (now != last) {
                last = now
                stableSince = System.currentTimeMillis()
            } else if (System.currentTimeMillis() - stableSince >= 1_000) {
                return
            }
        }
    }

    private fun connect(): MediaController {
        val token = SessionToken(context, ComponentName(context, LunaPlaybackService::class.java))
        var future: com.google.common.util.concurrent.ListenableFuture<MediaController>? = null
        instrumentation.runOnMainSync { future = MediaController.Builder(context, token).buildAsync() }
        return future!!.get(20, TimeUnit.SECONDS)
    }
}
