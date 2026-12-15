package com.luna.app

import android.os.Build
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.UiDevice
import com.luna.app.ui.NowPlayingTestTag
import com.luna.core.common.result.LunaResult
import com.luna.core.designsystem.components.LunaMiniPlayerTestTag
import com.luna.core.domain.model.RepeatMode
import com.luna.core.domain.model.Song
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
import java.util.concurrent.TimeUnit

/**
 * Now Playing in the real app, driven by the real PlaybackConnection, library database and lyrics repository.
 * Two generated tones are the queue. Each test checks the visible result and the real state it should change
 * (playback snapshot or database), then saves a screenshot. Nothing here is mocked.
 *
 * Lyrics are checked for the "no lyrics" state only: the generated tones have no lyrics, and this build never
 * queries remote providers.
 */
@RunWith(AndroidJUnit4::class)
class NowPlayingDeviceTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val instrumentation = DeviceTestSupport.instrumentation
    private val context = DeviceTestSupport.context
    private val entry get() = EntryPointAccessors.fromApplication(context, com.luna.app.LunaEntryPoint::class.java)
    private val playback get() = entry.playbackConnection()
    private val library get() = entry.libraryRepository()
    private val sdk = Build.VERSION.SDK_INT
    private val device get() = UiDevice.getInstance(instrumentation)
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
            library.songs().first()
        }.filter { it.title.startsWith(DeviceTestSupport.TONE_PREFIX) }.sortedBy { it.title }
        assertEquals(2, tones.size)
        onMain { playback.setRepeat(RepeatMode.OFF) }
        onMain { playback.setShuffle(false) }
        onMain { playback.setSpeed(1f) }
    }

    /** Leave the real database as found: no likes. */
    @After
    fun cleanUp() = runBlocking {
        tones.forEach { library.setLiked(it.id, false) }
    }

    @Test
    fun miniPlayerTapOpensNowPlayingAndBackClosesIt() {
        startPlayback()
        rule.onNodeWithTag(LunaMiniPlayerTestTag).performClick()
        rule.waitForIdle()
        rule.onNodeWithContentDescription("Close Now Playing").assertIsDisplayed()
        awaitInNowPlaying(tones[0].title)
        DeviceTestSupport.screenshot("nowplaying-api$sdk-01-open")

        // Back closes Now Playing and does not leave the app.
        device.pressBack()
        rule.waitForIdle()
        assertGone("Close Now Playing")
        rule.onNodeWithTag(LunaMiniPlayerTestTag).assertIsDisplayed()

        // The close button does the same.
        rule.onNodeWithTag(LunaMiniPlayerTestTag).performClick()
        rule.onNodeWithContentDescription("Close Now Playing").performClick()
        rule.waitForIdle()
        assertGone("Close Now Playing")
    }

    @Test
    fun playPauseNextPreviousAreRealPlaybackCommands() {
        startPlayback()
        openNowPlaying()

        rule.onNodeWithContentDescription("Pause").performClick()
        waitUntil("playback paused") { !playback.state.value.nowPlaying.isPlaying }
        rule.onNodeWithContentDescription("Play").performClick()
        waitUntil("playback resumed") { playback.state.value.nowPlaying.isPlaying }

        rule.onNodeWithContentDescription("Next").assertIsEnabled().performClick()
        waitUntil("moved to track 2") { playback.state.value.nowPlaying.queueIndex == 1 }
        awaitInNowPlaying(tones[1].title)

        rule.onNodeWithContentDescription("Previous").assertIsEnabled().performClick()
        waitUntil("moved back to track 1") { playback.state.value.nowPlaying.queueIndex == 0 }
        awaitInNowPlaying(tones[0].title)
        DeviceTestSupport.screenshot("nowplaying-api$sdk-02-transport")
    }

    @Test
    fun seekShuffleRepeatAndSpeedChangePlayback() {
        startPlayback()
        openNowPlaying()
        waitUntil("duration known") { playback.state.value.nowPlaying.durationMs > 0 }

        // Seek: the slider's accessibility action drives the same onValueChangeFinished path as a finger.
        val target = playback.state.value.nowPlaying.durationMs / 2
        rule.onNodeWithContentDescription("Seek position")
            .performSemanticsAction(SemanticsActions.SetProgress) { it(target.toFloat()) }
        waitUntil("seek to the middle") {
            kotlin.math.abs(playback.state.value.nowPlaying.positionMs - target) < 1_500
        }

        rule.onNodeWithContentDescription("Shuffle").performClick()
        waitUntil("shuffle on") { playback.state.value.nowPlaying.shuffle }
        rule.onNodeWithContentDescription("Shuffle").performClick()
        waitUntil("shuffle off") { !playback.state.value.nowPlaying.shuffle }

        rule.onNodeWithContentDescription("Repeat").performClick()
        waitUntil("repeat all") { playback.state.value.nowPlaying.repeatMode == RepeatMode.ALL }
        rule.onNodeWithContentDescription("Repeat").performClick()
        waitUntil("repeat one") { playback.state.value.nowPlaying.repeatMode == RepeatMode.ONE }
        rule.onNodeWithContentDescription("Repeat").performClick()
        waitUntil("repeat off") { playback.state.value.nowPlaying.repeatMode == RepeatMode.OFF }

        rule.onNodeWithContentDescription("Speed 1.5x").performClick()
        waitUntil("speed 1.5") { playback.state.value.speed == 1.5f }
        rule.onNodeWithContentDescription("Speed 1x").performClick()
        waitUntil("speed 1") { playback.state.value.speed == 1f }
    }

    @Test
    fun likeToggleWritesTheLibrary() {
        startPlayback()
        openNowPlaying()
        val id = tones[0].id
        runBlocking { library.setLiked(id, false) }

        rule.onNodeWithContentDescription("Add to liked").performClick()
        waitUntil("liked in database") { liked(id) }
        awaitDescription("Remove from liked")
        rule.onNodeWithContentDescription("Remove from liked").assertIsDisplayed()
        DeviceTestSupport.screenshot("nowplaying-api$sdk-03-liked")

        rule.onNodeWithContentDescription("Remove from liked").performClick()
        waitUntil("unliked in database") { !liked(id) }
        awaitDescription("Add to liked")
        rule.onNodeWithContentDescription("Add to liked").assertIsDisplayed()
    }

    @Test
    fun queueTabShowsTheQueueAndTappingAnItemSeeksToIt() {
        startPlayback()
        openNowPlaying()
        rule.onNodeWithText("Queue").performClick()
        rule.waitForIdle()
        awaitInNowPlaying(tones[1].title)
        DeviceTestSupport.screenshot("nowplaying-api$sdk-04-queue")

        inNowPlaying(tones[1].title).performClick()
        waitUntil("queue item 2 selected") { playback.state.value.nowPlaying.queueIndex == 1 }
    }

    @Test
    fun lyricsTabShowsTheNoLyricsStateForTonesWithoutLyrics() {
        startPlayback()
        openNowPlaying()
        rule.onNodeWithText("Lyrics").performClick()
        waitUntil("no-lyrics state") { npCount("No lyrics") > 0 }
        inNowPlaying("No lyrics").assertIsDisplayed()
        DeviceTestSupport.screenshot("nowplaying-api$sdk-05-lyrics-none")
    }

    @Test
    fun landscapeLayoutKeepsNowPlayingOpenAndUsable() {
        startPlayback()
        openNowPlaying()
        DeviceTestSupport.screenshot("nowplaying-api$sdk-06-portrait")

        device.setOrientationLeft()
        try {
            rule.waitForIdle()
            awaitDescription("Close Now Playing")
            rule.onNodeWithContentDescription("Close Now Playing").assertIsDisplayed()
            rule.onNodeWithContentDescription("Pause").assertIsEnabled()
            rule.onNodeWithText("Queue").assertIsDisplayed()
            DeviceTestSupport.screenshot("nowplaying-api$sdk-07-landscape")
        } finally {
            device.setOrientationNatural()
        }
        rule.waitForIdle()
        rule.onNodeWithContentDescription("Close Now Playing").assertIsDisplayed()
    }

    // --- helpers ---

    private fun startPlayback() {
        onMain { playback.play(tones, 0) }
        waitUntil("playback started") { playback.state.value.nowPlaying.isPlaying }
        rule.waitUntil(TimeUnit.SECONDS.toMillis(20)) {
            rule.onAllNodesWithTag(LunaMiniPlayerTestTag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun openNowPlaying() {
        rule.onNodeWithTag(LunaMiniPlayerTestTag).performClick()
        rule.onNodeWithContentDescription("Close Now Playing").assertIsDisplayed()
    }

    /** Nodes with [text] that belong to the Now Playing screen. The Library stays composed underneath it. */
    private fun npCount(text: String): Int =
        rule.onAllNodes(hasText(text) and hasAnyAncestor(hasTestTag(NowPlayingTestTag))).fetchSemanticsNodes().size

    private fun inNowPlaying(text: String) =
        rule.onAllNodes(hasText(text) and hasAnyAncestor(hasTestTag(NowPlayingTestTag))).onFirst()

    private fun awaitInNowPlaying(text: String) {
        waitUntil("'$text' shown in Now Playing") { npCount(text) > 0 }
        inNowPlaying(text).assertIsDisplayed()
    }

    private fun awaitDescription(description: String) {
        waitUntil("'$description' shown") {
            rule.onAllNodesWithContentDescription(description).fetchSemanticsNodes().isNotEmpty()
        }
    }

    /** Asserts that nothing matches, without relying on assertDoesNotExist (not in this Compose test version). */
    private fun assertGone(description: String) {
        assertTrue(
            "expected no node with content description '$description'",
            rule.onAllNodesWithContentDescription(description).fetchSemanticsNodes().isEmpty(),
        )
    }

    private fun liked(id: String): Boolean = runBlocking { library.getSong(id)?.liked == true }

    private fun waitUntil(what: String, timeoutMs: Long = 10_000, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (condition()) return
            Thread.sleep(100L)
        }
        assertTrue("timed out waiting for: $what", condition())
    }

    private fun <T> onMain(block: () -> T): T {
        var outcome: Result<T>? = null
        instrumentation.runOnMainSync { outcome = runCatching { block() } }
        return outcome!!.getOrThrow()
    }

}
