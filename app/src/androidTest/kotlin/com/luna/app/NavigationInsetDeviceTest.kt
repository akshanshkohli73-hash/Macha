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
 * D2: the library footer must not be covered by the mini player, and both must stay above the
 * navigation bar. The footer is shown by the real scan (LibraryViewModel.scanDevice, the same call the
 * library makes on first run); the test calls it through the activity's ViewModel store, so the text is
 * present deterministically. Positions come from the real layout (boundsInRoot), and the navigation-bar
 * inset is read from the window. Nothing is compared against a fixed margin.
 *
 * Both navigation modes are set through the system overlay manager and restored afterwards.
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

    companion object {
        private const val THREE_BUTTON = "com.android.internal.systemui.navbar.threebutton"
        private const val GESTURE = "com.android.internal.systemui.navbar.gestural"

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
    fun footerAndMiniPlayerStayAboveNavigationBarThreeButton() = checkMode(THREE_BUTTON, "threebutton")

    @Test
    fun footerAndMiniPlayerStayAboveNavigationBarGesture() = checkMode(GESTURE, "gesture")

    private var baselineNavBottom: Float = -1f
    private var lastThreeButtonNavBottom: Float = -1f

    private fun checkMode(overlay: String, mode: String) {
        val sdk = Build.VERSION.SDK_INT
        val original = activeNavOverlay()
        try {
            setNavOverlay(overlay)
            // Wait until the window reports the requested nav mode: this is the condition, not a sleep.
            val deadline = System.currentTimeMillis() + 15_000
            while (System.currentTimeMillis() < deadline && activeNavOverlay() != overlay) Thread.sleep(200)
            assertEquals("overlay $overlay did not become active", overlay, activeNavOverlay())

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
            val navBottom = navigationBarBottomPx()
            baselineNavBottom = if (mode == "gesture") lastThreeButtonNavBottom else navBottom
            if (mode == "threebutton") lastThreeButtonNavBottom = navBottom

            val log = listOf(
                "mode=$mode overlay=$overlay sdk=$sdk",
                "rootHeightPx=$rootHeight navigationBarBottomPx=$navBottom",
                // The overlay can report as active while the window keeps the previous inset. Record it,
                // so the evidence says whether this mode really changed the layout.
                "modeChangedInset=${navBottom != baselineNavBottom}",
                "footer top=${footer.top} bottom=${footer.bottom}",
                "mini   top=${mini.top} bottom=${mini.bottom}",
                "gapFooterToMiniPx=${mini.top - footer.bottom}",
            ).joinToString("\n", postfix = "\n")
            DeviceTestSupport.writeText("nav-api$sdk-$mode-measure", log)
            DeviceTestSupport.screenshot("nav-api$sdk-$mode-footer")

            assertTrue("footer must not be covered by the mini player: $log", footer.bottom <= mini.top)
            assertTrue("footer must be above the navigation bar: $log", footer.bottom <= rootHeight - navBottom)
            assertTrue("mini player must be above the navigation bar: $log", mini.bottom <= rootHeight - navBottom)
            assertTrue("footer must be on screen: $log", footer.top >= 0f && footer.bottom > footer.top)
            // No unnecessary empty space: the gap is the footer's own bottom padding (16 dp), not a large void.
            val sixteenDp = 16f * rule.activity.resources.displayMetrics.density
            assertTrue("gap between footer and mini player should be about 16 dp: $log", mini.top - footer.bottom <= sixteenDp + 2f)
        } finally {
            if (original != null && original != overlay) setNavOverlay(original)
        }
    }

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

    /** The overlay currently enabled for the navigation mode, or null when none is reported. */
    private fun activeNavOverlay(): String? {
        val listing = device.executeShellCommand("cmd overlay list")
        return listing.lines().firstOrNull { it.contains("[x]") && it.contains("navbar.") }
            ?.substringAfter("[x]")?.trim()
    }

    private fun setNavOverlay(target: String) {
        val other = if (target == THREE_BUTTON) GESTURE else THREE_BUTTON
        device.executeShellCommand("cmd overlay disable --user 0 $other")
        device.executeShellCommand("cmd overlay enable --user 0 $target")
    }

    private fun connect(): MediaController {
        val token = SessionToken(context, ComponentName(context, LunaPlaybackService::class.java))
        var future: com.google.common.util.concurrent.ListenableFuture<MediaController>? = null
        instrumentation.runOnMainSync { future = MediaController.Builder(context, token).buildAsync() }
        return future!!.get(20, TimeUnit.SECONDS)
    }
}
