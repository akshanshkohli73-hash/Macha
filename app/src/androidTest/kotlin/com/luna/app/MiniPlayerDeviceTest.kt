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
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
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
        // Every player event is recorded, so a failure says what playback did, not just what it was at one instant.
        val timeline = mutableListOf<String>()
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) { timeline.add("isPlaying=$isPlaying index=${controller.currentMediaItemIndex}") }
            override fun onPlaybackStateChanged(playbackState: Int) { timeline.add("state=${stateName(playbackState)}") }
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) { timeline.add("playWhenReady=$playWhenReady reason=$reason") }
            override fun onMediaItemTransition(mediaItem: androidx.media3.common.MediaItem?, reason: Int) { timeline.add("item=${controller.currentMediaItemIndex} reason=$reason") }
            override fun onPlayerError(error: PlaybackException) { timeline.add("error=${error.errorCodeName}: ${error.message}") }
        }
        onMain {
            controller.addListener(listener)
            // Track A carries test artwork and track B has none, so one skip shows the artwork-to-fallback change.
            val artwork = DeviceTestSupport.testArtworkUri()
            val items = tones.mapIndexed { i, song ->
                MediaMapping.toMediaItem(if (i == 0) song.copy(artworkUri = artwork) else song.copy(artworkUri = null))
            }
            controller.setMediaItems(items, 0, 0L)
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
        // Frames across the artwork change (the palette cross-fades over about 450 ms).
        for (k in 0..3) {
            rule.waitForIdle()
            DeviceTestSupport.screenshot("frame-api$sdk-next-$k")
            Thread.sleep(120L)
        }
        rule.waitForIdle()
        rule.onNodeWithContentDescription("Next track").assertIsNotEnabled()
        DeviceTestSupport.screenshot("miniplayer-api$sdk-02-after-next")

        // Play/pause: the real button toggles the real player.
        rule.onNodeWithContentDescription("Pause").performClick()
        rule.waitUntil(TimeUnit.SECONDS.toMillis(10)) { !onMain { controller.isPlaying } }
        rule.onNodeWithContentDescription("Play").assertIsDisplayed()
        DeviceTestSupport.screenshot("frame-api$sdk-paused")
        rule.onNodeWithContentDescription("Play").performClick()
        rule.waitUntil(TimeUnit.SECONDS.toMillis(10)) { onMain { controller.isPlaying } }
        rule.waitForIdle()
        DeviceTestSupport.screenshot("frame-api$sdk-resumed")

        // Swipe right on the bar goes back to the first track.
        timeline.add("marker before-swipe-right index=$currentIndex")
        rule.onNodeWithTag(LunaMiniPlayerTestTag).performTouchInput { swipeRight() }
        rule.waitUntil(TimeUnit.SECONDS.toMillis(10)) { currentIndex == 0 }
        rule.waitForIdle()

        // Swipe left goes forward again.
        timeline.add("marker before-swipe-left index=$currentIndex")
        rule.onNodeWithTag(LunaMiniPlayerTestTag).performTouchInput { swipeLeft() }
        rule.waitUntil(TimeUnit.SECONDS.toMillis(10)) { currentIndex == 1 }
        rule.waitForIdle()
        // The swipe must not change the user's play intent: playWhenReady stays true at once.
        assertTrue("swipe must not pause playback: ${dump(timeline)}", onMain { controller.playWhenReady })
        // Playback may spend a moment in BUFFERING while the next item is prepared. Wait for the real
        // isPlaying state, bounded to 10 s; a player stuck in buffering or error still fails here.
        rule.waitUntil(TimeUnit.SECONDS.toMillis(10)) { onMain { controller.isPlaying } }
        assertTrue("playback should continue after skipping: ${dump(timeline)}", onMain { controller.isPlaying })
        // The full state of the run, written for every run so repeated runs can be compared.
        DeviceTestSupport.writeText("playback-api$sdk-timeline", dump(timeline) + "\n" + timeline.joinToString("\n", postfix = "\n"))
        onMain { controller.removeListener(listener) }

        // The media notification, with its dedicated monochrome small icon, while playback runs.
        val device = androidx.test.uiautomator.UiDevice.getInstance(instrumentation)
        val title = onMain { controller.mediaMetadata.title?.toString().orEmpty() }
        assertTrue("the playing track should have a title", title.isNotEmpty())
        device.openNotification()
        // The shade must show the playing track's title. The screenshot is taken only after that check.
        val shown = device.wait(androidx.test.uiautomator.Until.hasObject(androidx.test.uiautomator.By.text(title)), 10_000)
        assertTrue("notification shade should show the playing track '$title'", shown)
        Thread.sleep(800L)
        DeviceTestSupport.screenshot("notification-api$sdk")
        // A notification action drives real playback: Pause in the shade stops the player, Play resumes it.
        device.findObject(androidx.test.uiautomator.By.desc("Pause"))?.click()
        assertTrue("shade Pause should stop playback", waitFor { !onMain { controller.isPlaying } })
        device.wait(androidx.test.uiautomator.Until.findObject(androidx.test.uiautomator.By.desc("Play")), 5_000)?.click()
        assertTrue("shade Play should resume playback", waitFor { onMain { controller.isPlaying } })
        device.pressBack()
    }

    private val currentIndex: Int get() = onMain { controller.currentMediaItemIndex }

    private fun waitFor(timeoutMs: Long = 10_000, condition: () -> Boolean): Boolean {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (condition()) return true
            Thread.sleep(100L)
        }
        return condition()
    }

    private fun dump(events: List<String>): String =
        "state=${onMain { stateName(controller.playbackState) }} playWhenReady=${onMain { controller.playWhenReady }} " +
            "isPlaying=${onMain { controller.isPlaying }} index=$currentIndex " +
            "item=${onMain { controller.currentMediaItem?.mediaMetadata?.title }} " +
            "events=[${events.joinToString("; ")}]"

    private fun stateName(state: Int): String = when (state) {
        Player.STATE_IDLE -> "IDLE"
        Player.STATE_BUFFERING -> "BUFFERING"
        Player.STATE_READY -> "READY"
        Player.STATE_ENDED -> "ENDED"
        else -> "UNKNOWN($state)"
    }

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
