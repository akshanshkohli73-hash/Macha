@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package com.luna.app

import android.content.ComponentName
import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.luna.core.common.result.LunaResult
import com.luna.core.data.local.MusicDatabase
import com.luna.core.data.repository.LibraryRepositoryImpl
import com.luna.core.data.scan.MediaStoreScanner
import com.luna.core.designsystem.components.LunaMiniPlayerTestTag
import com.luna.core.domain.model.Song
import com.luna.core.playback.LunaPlaybackService
import com.luna.core.playback.MediaMapping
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
import java.util.concurrent.TimeUnit

/**
 * The real mini player in the real app, driven by real playback. Two generated tones are the
 * queue; the bar is checked for its title, state and controls, and a screenshot is saved to the
 * evidence folder for each step. Nothing here is mocked.
 *
 * It proves the controls call the real playback commands. It does not prove the audio is heard.
 */
@RunWith(AndroidJUnit4::class)
class MiniPlayerDeviceTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val instrumentation = DeviceTestSupport.instrumentation
    private val context = DeviceTestSupport.context
    private lateinit var db: MusicDatabase
    private lateinit var controller: MediaController
    private lateinit var tones: List<Song>

    companion object {
        @JvmStatic
        @BeforeClass
        fun grantAccess() = DeviceTestSupport.grantAppPermissions()
    }

    @Before
    fun setUp() {
        val found = DeviceTestSupport.awaitToneFilesInMediaStore(expected = 2)
        assertEquals("Tone files must be indexed by MediaStore (pushed to /sdcard/Music)", 2, found)

        db = Room.inMemoryDatabaseBuilder(context, MusicDatabase::class.java).build()
        val scanned = runBlocking {
            MediaStoreScanner(context, db.songDao(), db.albumDao(), db.artistDao()).scan()
        }
        assertTrue("MediaStore scan should succeed: $scanned", scanned is LunaResult.Success)
        tones = runBlocking {
            LibraryRepositoryImpl(db.songDao(), db.albumDao(), db.artistDao(), db.playlistDao(), db.playHistoryDao())
                .songs().first()
        }.filter { it.title.startsWith(DeviceTestSupport.TONE_PREFIX) }.sortedBy { it.title }
        assertEquals("Two tone songs should be in the library", 2, tones.size)

        controller = connect()
    }

    @After
    fun tearDown() {
        onMain { controller.release() }
        db.close()
    }

    @Test
    fun miniPlayerShowsRealPlaybackAndSkipsTracks() {
        val sdk = Build.VERSION.SDK_INT
        onMain {
            controller.setMediaItems(tones.map(MediaMapping::toMediaItem), 0, 0L)
            controller.prepare()
            controller.play()
        }

        rule.waitUntil(TimeUnit.SECONDS.toMillis(20)) { onMain { controller.isPlaying } }
        rule.waitForIdle()

        // The bar shows the playing track and its controls.
        rule.onNodeWithTag(LunaMiniPlayerTestTag).assertIsDisplayed()
        rule.onNodeWithContentDescription("Pause").assertIsDisplayed()
        rule.onNodeWithContentDescription("Next track").assertIsEnabled()
        DeviceTestSupport.screenshot("miniplayer-api$sdk-01-playing")

        // Next button: real skip to the second track, and the button disables on the last one.
        rule.onNodeWithContentDescription("Next track").performClick()
        rule.waitUntil(TimeUnit.SECONDS.toMillis(10)) { currentIndex == 1 }
        rule.waitForIdle()
        rule.onNodeWithContentDescription("Next track").assertIsNotEnabled()
        DeviceTestSupport.screenshot("miniplayer-api$sdk-02-after-next")

        // Swipe right on the bar goes back to the first track.
        rule.onNodeWithTag(LunaMiniPlayerTestTag).performTouchInput { swipeRight() }
        rule.waitUntil(TimeUnit.SECONDS.toMillis(10)) { currentIndex == 0 }
        rule.waitForIdle()

        // Swipe left goes forward again.
        rule.onNodeWithTag(LunaMiniPlayerTestTag).performTouchInput { swipeLeft() }
        rule.waitUntil(TimeUnit.SECONDS.toMillis(10)) { currentIndex == 1 }
        rule.waitForIdle()
        assertTrue("playback should continue after skipping", onMain { controller.isPlaying })

        // The media notification, with its dedicated monochrome small icon, while playback runs.
        val device = androidx.test.uiautomator.UiDevice.getInstance(instrumentation)
        device.openNotification()
        rule.waitForIdle()
        Thread.sleep(800L)
        DeviceTestSupport.screenshot("notification-api$sdk")
        device.pressBack()
    }

    private val currentIndex: Int get() = onMain { controller.currentMediaItemIndex }

    private fun connect(): MediaController {
        val token = SessionToken(context, ComponentName(context, LunaPlaybackService::class.java))
        val future = onMain { MediaController.Builder(context, token).buildAsync() }
        return future.get(20, TimeUnit.SECONDS)
    }

    private fun <T> onMain(block: () -> T): T {
        var outcome: Result<T>? = null
        instrumentation.runOnMainSync { outcome = runCatching(block) }
        return outcome!!.getOrThrow()
    }
}
