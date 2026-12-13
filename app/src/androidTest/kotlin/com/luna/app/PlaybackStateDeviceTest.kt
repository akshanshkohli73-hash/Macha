package com.luna.app

import android.app.ActivityManager
import android.content.ComponentName
import android.os.SystemClock
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.util.concurrent.ListenableFuture
import com.luna.core.common.result.LunaResult
import com.luna.core.data.settings.PlaybackSettingsStore
import com.luna.core.domain.model.RepeatMode
import com.luna.core.domain.model.Song
import com.luna.core.playback.LunaPlaybackService
import com.luna.core.playback.MediaMapping
import com.luna.core.playback.PlaybackConnection
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit

/**
 * M1 on the real service: shuffle and repeat through PlaybackUiState, speed saved to DataStore, and the play-count
 * rule on the live player (a paused load, as a restore makes, must not count plays).
 *
 * Restoring the saved speed when a NEW service starts is covered by a JVM test of the rule (SpeedRestoreRuleTest).
 * On the emulator the service is not destroyed in-process after its controllers are released (see
 * [recordWhetherTheServiceCanRestartInProcess]), so that start-up path is not exercised on a device here.
 */
@RunWith(AndroidJUnit4::class)
class PlaybackStateDeviceTest {

    private val instrumentation = DeviceTestSupport.instrumentation
    private val context = DeviceTestSupport.context
    private val store = PlaybackSettingsStore(context)
    private val entry get() = EntryPointAccessors.fromApplication(context, LunaEntryPoint::class.java)

    private fun appConnection(): PlaybackConnection = entry.playbackConnection()

    @After
    fun resetSpeed() {
        val conn = appConnection()
        onMain { conn.connect() }
        onMain { conn.setSpeed(1f) }
        waitFor("speed reset to 1x", 15_000) { conn.state.value.speed == 1f }
        runBlocking { store.writeSpeed(1f) }
    }

    @Test
    fun shuffleAndRepeatReachThePlaybackStateAndMatchMedia3() {
        val conn = appConnection()
        onMain { conn.connect() }
        onMain { conn.setShuffle(true) }
        onMain { conn.setRepeat(RepeatMode.ONE) }
        waitFor("shuffle on and repeat one in the UI state", 15_000) {
            conn.state.value.shuffle && conn.state.value.repeatMode == RepeatMode.ONE
        }
        assertTrue(conn.state.value.nowPlaying.shuffle)
        assertEquals(RepeatMode.ONE, conn.state.value.repeatMode)

        onMain { conn.setShuffle(false) }
        onMain { conn.setRepeat(RepeatMode.ALL) }
        waitFor("shuffle off and repeat all in the UI state", 15_000) {
            !conn.state.value.shuffle && conn.state.value.repeatMode == RepeatMode.ALL
        }
        assertFalse(conn.state.value.shuffle)
        assertEquals(RepeatMode.ALL, conn.state.value.repeatMode)

        onMain { conn.setRepeat(RepeatMode.OFF) }
        waitFor("repeat off in the UI state", 15_000) { conn.state.value.repeatMode == RepeatMode.OFF }
    }

    @Test
    fun chosenSpeedIsSavedToDataStore() {
        val conn = appConnection()
        onMain { conn.connect() }
        onMain { conn.setSpeed(1.5f) }
        waitFor("speed 1.5x applied", 15_000) { conn.state.value.speed == 1.5f }
        waitFor("speed 1.5x written to DataStore", 15_000) { runBlocking { store.readSpeed() } == 1.5f }
    }

    /**
     * M1.6 on the live service. A restore loads the saved queue paused. Those loads must not count as plays, so the
     * play counts must be the same after the load as before it. Uses the app's real database through the entry point.
     */
    @Test
    fun pausedQueueLoadDoesNotIncrementPlayCounts() {
        val songDao = entry.songDao()
        val tones = runBlocking {
            DeviceTestSupport.awaitToneFilesInMediaStore(expected = 2)
            val scanned = entry.mediaStoreScanner().scan()
            assertTrue("scan: $scanned", scanned is LunaResult.Success)
            entry.libraryRepository().songs().first()
        }.filter { it.title.startsWith(DeviceTestSupport.TONE_PREFIX) }.sortedBy { it.title }
        assertEquals(2, tones.size)

        val before = runBlocking { tones.map { songDao.getById(it.id)?.playCount ?: -1 } }
        val controller = connectController()
        try {
            onMain {
                controller.pause()
                controller.stop()
                controller.clearMediaItems()
                controller.setMediaItems(tones.map(MediaMapping::toMediaItem), 0, 0L)
                controller.prepare()
            }
            waitFor("paused queue loaded", 20_000) { onMain { controller.mediaItemCount } == 2 }
            SystemClock.sleep(1_500)
            assertFalse("the loaded queue must stay paused", onMain { controller.playWhenReady })
            val after = runBlocking { tones.map { songDao.getById(it.id)?.playCount ?: -1 } }
            assertEquals("a paused load must not count plays", before, after)
        } finally {
            onMain {
                controller.stop()
                controller.clearMediaItems()
                controller.release()
            }
        }
    }

    /** Loads the two tones into [controller] (paused or not) and returns the tones in order. */
    private fun loadTones(controller: MediaController, playNow: Boolean) {
        onMain {
            controller.pause()
            controller.stop()
            controller.clearMediaItems()
            controller.setMediaItems(tonesInOrder.map(MediaMapping::toMediaItem), 0, 0L)
            controller.prepare()
            if (playNow) controller.play()
        }
    }

    private val tonesInOrder: List<Song> by lazy {
        runBlocking {
            DeviceTestSupport.awaitToneFilesInMediaStore(expected = 2)
            val scanned = entry.mediaStoreScanner().scan()
            assertTrue("scan: $scanned", scanned is LunaResult.Success)
            entry.libraryRepository().songs().first()
        }.filter { it.title.startsWith(DeviceTestSupport.TONE_PREFIX) }.sortedBy { it.title }
    }

    private fun playCounts(): List<Int> {
        val dao = entry.songDao()
        return runBlocking { tonesInOrder.map { dao.getById(it.id)?.playCount ?: -1 } }
    }

    /** M1.6: the user presses Play on a restored (paused) track. That play counts once; pause and resume do not. */
    @Test
    fun pressingPlayOnARestoredTrackCountsItOnce() {
        val controller = connectController()
        try {
            loadTones(controller, playNow = false)
            waitFor("paused queue loaded", 20_000) { onMain { controller.mediaItemCount } == 2 }
            val before = playCounts()
            onMain { controller.play() }
            waitFor("playback after Play", 15_000) { onMain { controller.isPlaying } }
            waitFor("count of the first track after its first play", 15_000) { playCounts()[0] == before[0] + 1 }
            assertEquals("the second track was not played", before[1], playCounts()[1])

            onMain { controller.pause() }
            waitFor("paused", 10_000) { !onMain { controller.isPlaying } }
            onMain { controller.play() }
            waitFor("resumed", 10_000) { onMain { controller.isPlaying } }
            SystemClock.sleep(1_000)
            assertEquals("pause and resume are not a new play", before[0] + 1, playCounts()[0])
        } finally {
            onMain { controller.stop(); controller.clearMediaItems(); controller.release() }
        }
    }

    /** M1.6: skipping counts the track the user moves to, once; the track left is not counted again. */
    @Test
    fun skippingToTheNextTrackCountsItOnce() {
        val controller = connectController()
        try {
            loadTones(controller, playNow = true)
            waitFor("playback starts", 15_000) { onMain { controller.isPlaying } }
            waitFor("first track counted", 15_000) { playCounts()[0] >= 1 }
            val before = playCounts()
            onMain { controller.seekToNext() }
            waitFor("second track is current", 15_000) { onMain { controller.currentMediaItemIndex } == 1 }
            waitFor("second track counted", 15_000) { playCounts()[1] == before[1] + 1 }
            SystemClock.sleep(1_000)
            assertEquals("the track left is not counted again", before[0], playCounts()[0])
        } finally {
            onMain { controller.stop(); controller.clearMediaItems(); controller.release() }
        }
    }

    /** M1.6: a natural end counts the next track once, not twice (the end and the start are one event). */
    @Test
    fun naturalCompletionCountsTheNextTrackOnce() {
        val controller = connectController()
        try {
            loadTones(controller, playNow = true)
            waitFor("playback starts", 15_000) { onMain { controller.isPlaying } }
            val before = playCounts()
            val nearEnd = onMain { controller.duration } - 1_500
            onMain { controller.seekTo(nearEnd) }
            waitFor("auto-advance to the second track", 20_000) { onMain { controller.currentMediaItemIndex } == 1 }
            waitFor("second track counted", 15_000) { playCounts()[1] == before[1] + 1 }
            SystemClock.sleep(1_000)
            assertEquals("completion must count the next track exactly once", before[1] + 1, playCounts()[1])
        } finally {
            onMain { controller.stop(); controller.clearMediaItems(); controller.release() }
        }
    }

    /** M1.6: repeat-one loops the same play; a loop must not add a count. */
    @Test
    fun repeatOneLoopDoesNotCountAgain() {
        val controller = connectController()
        try {
            onMain { controller.repeatMode = Player.REPEAT_MODE_ONE }
            loadTones(controller, playNow = true)
            waitFor("playback starts", 15_000) { onMain { controller.isPlaying } }
            val before = playCounts()
            val nearEnd = onMain { controller.duration } - 1_500
            onMain { controller.seekTo(nearEnd) }
            // The loop returns to the start of the same track.
            waitFor("the track looped", 20_000) { onMain { controller.currentPosition } < 1_000L }
            SystemClock.sleep(1_000)
            assertEquals("a repeat-one loop is the same play", before, playCounts())
        } finally {
            onMain { controller.repeatMode = Player.REPEAT_MODE_OFF; controller.stop(); controller.clearMediaItems(); controller.release() }
        }
    }

    /**
     * Evidence, not a pass/fail check: tries to destroy the service in-process (release every controller in this
     * process, stop playback, wait) and records what keeps it alive. The result is written to the evidence folder.
     */
    @Test
    fun recordWhetherTheServiceCanRestartInProcess() {
        val conn = appConnection()
        onMain { conn.connect() }
        val controller = connectController()
        onMain {
            controller.pause()
            controller.stop()
            controller.clearMediaItems()
            controller.release()
        }
        onMain { conn.release() }
        val deadline = SystemClock.uptimeMillis() + 30_000
        while (serviceRunning() && SystemClock.uptimeMillis() < deadline) SystemClock.sleep(500)
        val report = "destroyedInProcess=${!serviceRunning()}\n${serviceDiagnostics()}\n"
        DeviceTestSupport.writeText("service-restart-api${android.os.Build.VERSION.SDK_INT}", report)
        // Leave the app's connection usable for the tests that follow.
        onMain { conn.connect() }
    }

    private fun connectController(): MediaController {
        val token = SessionToken(context, ComponentName(context, LunaPlaybackService::class.java))
        var future: ListenableFuture<MediaController>? = null
        instrumentation.runOnMainSync { future = MediaController.Builder(context, token).buildAsync() }
        return future!!.get(20, TimeUnit.SECONDS)
    }

    /** MediaController must be used on the main thread (the UI does; tests must too). */
    private fun <T> onMain(block: () -> T): T {
        var result: T? = null
        instrumentation.runOnMainSync { result = block() }
        @Suppress("UNCHECKED_CAST")
        return result as T
    }

    private fun serviceRunning(): Boolean = serviceInfos().isNotEmpty()

    private fun serviceInfos(): List<ActivityManager.RunningServiceInfo> {
        val am = context.getSystemService(ActivityManager::class.java)
        @Suppress("DEPRECATION")
        return am.getRunningServices(Int.MAX_VALUE).filter { it.service.className == LunaPlaybackService::class.java.name }
    }

    private fun serviceDiagnostics(): String =
        serviceInfos().joinToString("; ") {
            "started=${it.started} clientCount=${it.clientCount} foreground=${it.foreground} " +
                "crashCount=${it.crashCount} pid=${it.pid}"
        }.ifEmpty { "no service instance" }

    private fun waitFor(what: String, timeoutMs: Long, condition: () -> Boolean) {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        while (!condition()) {
            if (SystemClock.uptimeMillis() > deadline) throw AssertionError("Timed out waiting for: $what")
            SystemClock.sleep(100)
        }
    }
}
