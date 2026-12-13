package com.luna.app

import android.app.ActivityManager
import android.content.ComponentName
import android.os.SystemClock
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.luna.core.data.local.entity.QueueEntity
import com.luna.core.data.settings.PlaybackSettingsStore
import com.luna.core.common.result.LunaResult
import com.luna.core.domain.model.RepeatMode
import com.luna.core.playback.LunaPlaybackService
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
 * Shuffle, repeat and speed through the real service, and the speed restore after the service restarts.
 *
 * The restart is a real service destruction: the application's own [PlaybackConnection] is released, the test waits
 * until [LunaPlaybackService] is no longer running, then connects again. A new service instance restores the saved
 * speed. This is an in-process restart, not a process kill (see docs/MILESTONE_G_REPORT.md).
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
        // Leave the saved speed at 1x for the other tests.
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
    fun speedIsPersistedAndRestoredAfterServiceRestart() {
        val conn = appConnection()
        onMain { conn.connect() }
        onMain { conn.setSpeed(1.5f) }
        waitFor("speed 1.5x applied", 15_000) { conn.state.value.speed == 1.5f }
        assertEquals("speed must be saved to DataStore", 1.5f, runBlocking { store.readSpeed() } ?: -1f, 0f)

        stopPlaybackAndReleaseAll(conn)
        waitFor("service destroyed after release", 30_000) { !serviceRunning() }

        onMain { conn.connect() }
        waitFor("saved speed restored by the new service", 20_000) { conn.state.value.speed == 1.5f }
        assertEquals(1.5f, conn.state.value.speed, 0f)
    }

    /**
     * M1.6: restoring a saved queue loads its items paused. Those loads must not count as plays, so the play counts
     * are the same after the restart as before it. Uses the app's real database through the entry point.
     */
    @Test
    fun restoringASavedQueueDoesNotIncrementPlayCounts() {
        val songDao = entry.songDao()
        val tones = runBlocking {
            DeviceTestSupport.awaitToneFilesInMediaStore(expected = 2)
            val scanned = entry.mediaStoreScanner().scan()
            assertTrue("scan: $scanned", scanned is LunaResult.Success)
            entry.libraryRepository().songs().first()
        }.filter { it.title.startsWith(DeviceTestSupport.TONE_PREFIX) }.sortedBy { it.title }
        assertEquals(2, tones.size)

        val conn = appConnection()
        onMain { conn.connect() }
        stopPlaybackAndReleaseAll(conn)
        waitFor("service destroyed before seeding the queue", 30_000) { !serviceRunning() }
        // onDestroy writes the (empty) queue on an IO thread; let it land before the test seeds its own queue.
        SystemClock.sleep(1_000)

        val before = runBlocking { tones.map { songDao.getById(it.id)?.playCount ?: -1 } }
        runBlocking {
            entry.queueDao().set(
                QueueEntity(
                    songIds = tones.map { it.id },
                    index = 0,
                    repeatMode = "OFF",
                    shuffle = false,
                    positionMs = 0L,
                ),
            )
        }
        try {
            onMain { conn.connect() }
            waitFor("saved queue restored into the service", 20_000) { conn.state.value.nowPlaying.queue.size == 2 }
            SystemClock.sleep(1_000)
            val after = runBlocking { tones.map { songDao.getById(it.id)?.playCount ?: -1 } }
            assertEquals("restoring a paused queue must not count plays", before, after)
            assertFalse("restored queue must stay paused", conn.state.value.nowPlaying.isPlaying)
        } finally {
            runBlocking { entry.queueDao().set(QueueEntity(songIds = emptyList(), index = 0, repeatMode = "OFF", shuffle = false, positionMs = 0L)) }
        }
    }

    /**
     * A playing player keeps the service in the foreground, so it is not destroyed when controllers are released.
     * Stop playback through a fresh controller, then release every controller in this process: the app's singleton
     * and the test's own. Only then can the service be destroyed.
     */
    private fun stopPlaybackAndReleaseAll(conn: PlaybackConnection) {
        val token = SessionToken(context, ComponentName(context, LunaPlaybackService::class.java))
        var future: ListenableFuture<MediaController>? = null
        instrumentation.runOnMainSync { future = MediaController.Builder(context, token).buildAsync() }
        val controller = future!!.get(20, TimeUnit.SECONDS)
        onMain {
            controller.stop()
            controller.clearMediaItems()
        }
        onMain { controller.release() }
        onMain { conn.release() }
    }

    /** MediaController must be used on the main thread (the UI does; tests must too). */
    private fun onMain(block: () -> Unit) {
        instrumentation.runOnMainSync { block() }
    }

    private fun serviceRunning(): Boolean {
        val am = context.getSystemService(ActivityManager::class.java)
        @Suppress("DEPRECATION")
        return am.getRunningServices(Int.MAX_VALUE).any { it.service.className == LunaPlaybackService::class.java.name }
    }

    private fun waitFor(what: String, timeoutMs: Long, condition: () -> Boolean) {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        while (!condition()) {
            if (SystemClock.uptimeMillis() > deadline) throw AssertionError("Timed out waiting for: $what")
            SystemClock.sleep(100)
        }
    }
}
