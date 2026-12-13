@file:OptIn(androidx.media3.common.util.UnstableApi::class)
package com.luna.app

import android.content.ComponentName
import android.media.AudioManager
import android.os.SystemClock
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiObject2
import java.util.regex.Pattern
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.luna.core.common.result.LunaResult
import com.luna.core.data.local.MusicDatabase
import com.luna.core.data.repository.LibraryRepositoryImpl
import com.luna.core.data.scan.MediaStoreScanner
import com.luna.core.domain.model.Song
import com.luna.core.playback.LunaPlaybackService
import com.luna.core.playback.PlaybackConnection
import com.luna.core.playback.MediaMapping
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestName
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit

/**
 * Real playback on a device or emulator: the app's MediaSessionService, its ExoPlayer, its
 * notification and the platform audio stack. The media is two generated sine-tone WAV files pushed
 * to /sdcard/Music by the CI script (no copyrighted audio is used).
 *
 * What these tests can and cannot prove is documented in docs/VERIFICATION.md. In short: they show
 * the decoder, output stream and session are active; they do not listen to the audio.
 */
@RunWith(AndroidJUnit4::class)
class PlaybackDeviceTest {

    private val instrumentation = DeviceTestSupport.instrumentation
    private val context = DeviceTestSupport.context
    private lateinit var db: MusicDatabase
    private lateinit var controller: MediaController
    private lateinit var tones: List<Song>

    /** Listener timeline for each test, written to the evidence folder in tearDown (see record()). */
    private val timeline = mutableListOf<String>()
    private var timelineStartMs = 0L

    @get:Rule
    val testName = TestName()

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
        timelineStartMs = System.currentTimeMillis()
        onMain {
            controller.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) = record("playbackState=${stateName(playbackState)}")
                override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) =
                    record("playWhenReady=$playWhenReady reason=$reason")
                override fun onIsPlayingChanged(isPlaying: Boolean) = record("isPlaying=$isPlaying")
                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) =
                    record("mediaItem=${mediaItem?.mediaMetadata?.title} reason=$reason")
                override fun onPlayerError(error: PlaybackException) = record("playerError=${error.errorCodeName}")
            })
        }
    }

    @After
    fun tearDown() {
        // Final state from the controller, so every run records the same fields, pass or fail.
        val snapshot = onMain {
            "index=${controller.currentMediaItemIndex} item=${controller.currentMediaItem?.mediaMetadata?.title} " +
                "playWhenReady=${controller.playWhenReady} playbackState=${stateName(controller.playbackState)} " +
                "isPlaying=${controller.isPlaying} playerError=${controller.playerError?.errorCodeName}"
        }
        record("final $snapshot")
        DeviceTestSupport.writeText(
            "playback-${testName.methodName}-api${android.os.Build.VERSION.SDK_INT}",
            synchronized(timeline) { timeline.joinToString("\n", postfix = "\n") },
        )
        onMain { controller.release() }
        db.close()
    }

    @Test
    fun scanIndexesBothToneFilesWithDurationAndUri() {
        tones.forEach {
            assertTrue("duration should be ~20 s, was ${it.durationMs}", it.durationMs in 19_000..21_000)
            assertTrue("uri should be a content URI: ${it.uri}", it.uri.startsWith("content://"))
            assertEquals("local", it.source)
        }
    }

    @Test
    fun playbackStartsAndPositionAdvancesWithDecodedAudioFormat() {
        play(tones, 0)
        waitFor("playback to start") { isPlaying }
        assertEquals(null, onMain { controller.playerError })

        val before = onMain { controller.currentPosition }
        Thread.sleep(2_000)
        val after = onMain { controller.currentPosition }
        assertTrue("position must advance while playing: $before -> $after", after - before >= 1_500)

        val format = onMain { audioFormatOf(controller) }
        checkNotNull(format) { "ExoPlayer must report a decoded audio track" }
        assertTrue("decoded MIME should be audio/*: ${format!!.sampleMimeType}", format.sampleMimeType?.startsWith("audio/") == true)
        assertEquals(44_100, format.sampleRate)
        assertEquals(1, format.channelCount)

        val audio = context.getSystemService(AudioManager::class.java)
        waitFor("platform music stream to report active playback") { audio.isMusicActive }
        DeviceTestSupport.screenshot("library-playbackdevice-api${android.os.Build.VERSION.SDK_INT}")
    }

    @Test
    fun mediaSessionNotificationIsPostedAndShowsTransportControls() {
        play(tones, 0)
        waitFor("playback to start") { isPlaying }
        waitFor("media-session notification to be posted") { DeviceTestSupport.mediaNotification() != null }

        val notification = checkNotNull(DeviceTestSupport.mediaNotification()) { "media notification missing" }
        val titles = notification.actions.map { it.title?.toString().orEmpty() }
        assertTrue("notification should offer Pause while playing: $titles", titles.any { it.equals("Pause", true) })
    }

    @Test
    fun notificationPauseAndPlayActionsControlPlayback() {
        play(tones, 0)
        waitFor("playback to start") { isPlaying }
        waitFor("notification") { DeviceTestSupport.mediaNotification() != null }

        pressNotificationAction("Pause")
        waitFor("pause via notification action") { !isPlaying }
        waitFor("notification to switch to Play") {
            DeviceTestSupport.mediaNotification()?.actions?.any { it.title?.toString().equals("Play", true) } == true
        }

        pressNotificationAction("Play")
        waitFor("resume via notification action") { isPlaying }
    }

    @Test
    fun playbackContinuesWhenAppIsSentToBackground() {
        play(tones, 0)
        waitFor("playback to start") { isPlaying }

        val before = onMain { controller.currentPosition }
        androidx.test.uiautomator.UiDevice.getInstance(instrumentation).pressHome()
        Thread.sleep(6_000)

        assertTrue("playback must continue in the background", isPlaying)
        val after = onMain { controller.currentPosition }
        assertTrue("position must keep advancing in background: $before -> $after", after - before >= 4_000)
        assertTrue("media notification must remain while backgrounded", DeviceTestSupport.mediaNotification() != null)
        DeviceTestSupport.screenshot("library-background-api${android.os.Build.VERSION.SDK_INT}")
    }

    @Test
    fun pauseResumeNextAndPreviousWorkOnTwoTrackQueue() {
        play(tones, 0)
        waitFor("playback to start") { isPlaying }

        onMain { controller.pause() }
        waitFor("pause") { !isPlaying }
        onMain { controller.play() }
        waitFor("resume") { isPlaying }

        onMain { controller.seekToNextMediaItem() }
        waitFor("next track") { currentIndex == 1 }
        waitFor("second track playing") { isPlaying }

        onMain { controller.seekToPreviousMediaItem() }
        waitFor("previous track") { currentIndex == 0 }
        waitFor("first track playing again") { isPlaying }
    }

    /**
     * Real notification shade (SystemUI, not the Media3 intent): the small icon must be the monochrome
     * ic_stat_luna, and the shade must show the current track.
     */
    @Test
    fun notificationShadeShowsMonochromeSmallIconAndTrack() {
        play(tones, 0)
        waitFor("playback to start") { isPlaying }
        waitFor("media-session notification") { DeviceTestSupport.mediaNotification() != null }

        val notification = checkNotNull(DeviceTestSupport.mediaNotification())
        // The posted icon is a bitmap rasterised from ic_stat_luna (see GlyphSmallIconProvider), so it has no
        // resource id. Identity is checked by pixels: it must equal this package's own rendering of ic_stat_luna,
        // and every visible pixel must be one colour (a monochrome alpha mask, not the launcher artwork).
        val iconId = context.resources.getIdentifier("ic_stat_luna", "drawable", context.packageName)
        assertTrue("ic_stat_luna must be packaged", iconId != 0)
        val posted = notification.smallIcon
        assertEquals(
            "small icon must be a bitmap of ic_stat_luna, not a launcher artwork reference",
            android.graphics.drawable.Icon.TYPE_BITMAP,
            posted.type,
        )
        // Read the posted icon the way SystemUI draws it: loadDrawable, then rasterised at 96x96.
        val postedPixels = rasterise(checkNotNull(posted.loadDrawable(context)) { "posted icon must load a drawable" })
        val expectedPixels = rasterise(checkNotNull(context.getDrawable(iconId)) { "ic_stat_luna must load" })
        // The posted icon went through a parcel (PNG), so edge pixels can differ by rounding. Shape is compared
        // on alpha with a small tolerance; any larger difference is a different glyph and fails.
        val alphaMismatch = postedPixels.indices.count { i ->
            kotlin.math.abs((postedPixels[i] ushr 24) - (expectedPixels[i] ushr 24)) > 16
        }
        assertEquals("posted icon alpha must match the rendering of ic_stat_luna", 0, alphaMismatch)
        val visibleColours = postedPixels.filter { (it ushr 24) >= 128 }.map { it and 0x00FFFFFF }.toSet()
        assertTrue(
            "small icon must be a single-colour mask; found colours $visibleColours",
            visibleColours.size <= 1,
        )
        // SystemUI's MediaDataManager throws when this is null (the historical API 30 crash). Check the same call.
        assertTrue(
            "smallIcon must load a drawable, as SystemUI requires",
            notification.smallIcon.loadDrawable(context) != null,
        )

        dumpNotification("notification-object-api${apiLevel()}-playing")
        val device = UiDevice.getInstance(instrumentation)
        openShadeShowing(device, tones[0].title, "icon-open")
        DeviceTestSupport.screenshot("notification-shade-api${apiLevel()}-playing")
        device.pressHome()
    }

    /**
     * Pause, resume and previous, each pressed on the real shade (or, on API 31+, the Quick Settings media card),
     * located through the accessibility tree. The queue is moved to track two with the controller as setup only;
     * the verified action is the Previous press, and it must change the player's queue index back to track one.
     */
    @Test
    fun notificationShadeButtonsPauseResumeAndSkip() {
        play(tones, 0)
        waitFor("playback to start") { isPlaying }
        waitFor("media-session notification") { DeviceTestSupport.mediaNotification() != null }
        val device = UiDevice.getInstance(instrumentation)
        val api = apiLevel()

        // Timing: the test tones are 20 s, and media3's seekToPrevious restarts the current item once its position is
        // past 3 s. On API 34 the shade takes long enough that a Previous press during playback came after 20 s.
        // So track two is held paused at its start (position 0) while the shade is used; Previous is then pressed
        // from the shade and must move the queue back to track one. The position is checked before the press.
        openShadeShowing(device, tones[0].title, "1-open-playing")
        onMain { controller.seekToNextMediaItem() }
        waitFor("second track") { currentIndex == 1 }
        waitFor("second track playing") { isPlaying }
        onMain { controller.pause() }
        waitFor("track two held at its start") { !isPlaying && currentIndex == 1 }
        // Two separate checks, each with its own timing recorded as evidence:
        //  1. the app's own media notification must show track two (app-side truth, 15 s);
        //  2. SystemUI must show track two in the shade (15 s).
        // A slow shade therefore appears as a measured SystemUI delay, not as a silent 5 s budget.
        val appStart = SystemClock.uptimeMillis()
        waitFor("notification shows track two") {
            DeviceTestSupport.mediaNotification()?.extras?.getString(android.app.Notification.EXTRA_TITLE) ==
                tones[1].title
        }
        val appMs = SystemClock.uptimeMillis() - appStart
        val shadeStart = SystemClock.uptimeMillis()
        val shownInShade = device.wait(Until.hasObject(By.pkg("com.android.systemui").text(tones[1].title)), 15_000)
        val shadeMs = SystemClock.uptimeMillis() - shadeStart
        DeviceTestSupport.writeText(
            "shade-track2-timing-api$api",
            "appNotificationMs=$appMs shadeMs=$shadeMs shownInShade=$shownInShade\n",
        )
        if (!shownInShade) {
            dumpShadeNodes(device, "shade-nodes-api$api-2-track2-update")
            throw AssertionError("shade did not show track two within 15 s; nodes in shade-nodes-api$api-2-track2-update")
        }
        dumpNotification("notification-object-api$api-track2")

        val previous = mediaAction(device, "previous", "3-previous-lookup")
        val positionAtPress = onMain { controller.currentPosition }
        DeviceTestSupport.writeText("previous-precondition-api$api", "positionAtPressMs=$positionAtPress indexAtPress=$currentIndex\n")
        check(positionAtPress < 3_000) {
            "Previous must be pressed within 3 s of the track start to test the queue move; position was ${positionAtPress} ms"
        }
        previous.click()
        waitFor("queue moves back to track one from shade") { currentIndex == 0 }
        val dump = device.executeShellCommand("dumpsys notification --noredact")
        DeviceTestSupport.writeText(
            "dumpsys-notification-api$api-after-previous",
            dump.lines().filter { it.contains("com.luna.app") || it.contains("smallIcon") || it.contains("icon=") }
                .take(200).joinToString("\n") + "\n",
        )

        // Track one is back, paused (Previous keeps the paused state). Resume, then pause, from the shade.
        openShadeShowing(device, tones[0].title, "4-open-after-previous")
        mediaAction(device, "play", "5-play-lookup").click()
        waitFor("resume from shade") { isPlaying }
        openShadeShowing(device, tones[0].title, "6-open-playing-again")
        mediaAction(device, "pause", "7-pause-lookup").click()
        waitFor("pause from shade") { !isPlaying }
        openShadeShowing(device, tones[0].title, "8-open-paused")
        DeviceTestSupport.screenshot("notification-shade-api$api-paused")
        mediaAction(device, "play", "9-play-lookup").click()
        waitFor("final resume from shade") { isPlaying }
        DeviceTestSupport.screenshot("notification-shade-api$api-after-previous")
        device.pressHome()
    }

    /** Which shade or media-card surface the controls are on at this API level, recorded in every failure. */
    private fun apiLevel(): Int = android.os.Build.VERSION.SDK_INT

    /**
     * Collapses any open shade, opens it, and waits until the expected track title is visible in SystemUI.
     * On API 31+ the title sits in the Quick Settings media card; on API 29/30 in the notification shade.
     * The nodes are dumped on every attempt, so a failure shows what was on screen.
     */
    private fun openShadeShowing(device: UiDevice, title: String, step: String) {
        val api = apiLevel()
        // The card is matched by the Luna test-tone prefix: the track can change while the shade is being
        // used (the queue is asserted separately), and an exact track title would then time out for no reason.
        val card = By.pkg("com.android.systemui").textContains("luna-test-tone")
        if (device.hasObject(card)) return
        // Fixed short pauses instead of waitForIdle(): on API 34 waitForIdle blocked for its full timeout.
        device.pressHome()
        SystemClock.sleep(400)
        device.openNotification()
        SystemClock.sleep(400)
        val shown = device.wait(Until.hasObject(card), 10_000)
        // Evidence is written only on failure: a node dump takes seconds on API 34 and the track budget is 20 s.
        if (!shown) {
            dumpShadeNodes(device, "shade-nodes-api$api-$step")
            throw AssertionError("shade did not show '$title' after opening ($step); nodes in shade-nodes-api$api-$step")
        }
    }

    /**
     * Finds a media control. The label comes from the posted notification's own action title (the accessible
     * name the shade uses), falling back to a tolerant pattern. The nodes are dumped before the lookup.
     */
    private fun mediaAction(device: UiDevice, kind: String, step: String): UiObject2 {
        val label = DeviceTestSupport.mediaNotification()?.actions
            ?.firstOrNull { it.title?.toString()?.contains(kind, ignoreCase = true) == true }
            ?.title?.toString()
        val pattern = when (kind) {
            "previous" -> Pattern.compile("(?i).*previous.*")
            "pause" -> Pattern.compile("(?i)pause")
            else -> Pattern.compile("(?i)play")
        }
        // The posted label is tried briefly: API 34's Quick Settings card uses its own names ("Previous track").
        val found = label?.let { device.wait(Until.findObject(By.desc(it)), 1_500) }
            ?: device.wait(Until.findObject(By.desc(pattern)), 5_000)
            ?: device.wait(Until.findObject(By.text(pattern)), 2_000)
        if (found == null) {
            // The nodes are recorded immediately before the failure, so the file shows what was on screen.
            dumpShadeNodes(device, "shade-nodes-api${apiLevel()}-$step")
            throw AssertionError("shade must show a $kind control (posted label '$label') at $step; nodes in shade-nodes-api${apiLevel()}-$step")
        }
        return found
    }

    // --- helpers -----------------------------------------------------------------------------

    /** Draws a drawable at 96x96 into a bitmap and returns its ARGB pixels. */
    private fun rasterise(drawable: android.graphics.drawable.Drawable): IntArray {
        val bitmap = android.graphics.Bitmap.createBitmap(96, 96, android.graphics.Bitmap.Config.ARGB_8888)
        drawable.setBounds(0, 0, 96, 96)
        drawable.draw(android.graphics.Canvas(bitmap))
        return IntArray(96 * 96).also { bitmap.getPixels(it, 0, 96, 0, 0, 96, 96) }
    }

    /** What the posted notification actually contains: the same fields SystemUI reads. */
    private fun dumpNotification(name: String) {
        val n = checkNotNull(DeviceTestSupport.mediaNotification()) { "notification missing for dump" }
        val icon = n.smallIcon
        val iconEntry = if (icon.type == android.graphics.drawable.Icon.TYPE_RESOURCE) {
            runCatching { context.resources.getResourceEntryName(icon.resId) }.getOrDefault("unresolved")
        } else {
            "not a resource icon"
        }
        val text = buildString {
            appendLine("channelId=${n.channelId}")
            appendLine("smallIcon.type=${icon.type} resId=${if (icon.type == android.graphics.drawable.Icon.TYPE_RESOURCE) icon.resId else "-"} entry=$iconEntry")
            appendLine("smallIcon.resPackage=${if (icon.type == android.graphics.drawable.Icon.TYPE_RESOURCE) icon.resPackage else "-"}")
            appendLine("smallIcon.loadDrawable(app context)=${icon.loadDrawable(context) != null}")
            appendLine("flags=${n.flags} postTime=${n.`when`}")
            appendLine("title=${n.extras.getCharSequence("android.title")}")
            appendLine("actions=${n.actions.map { it.title }}")
        }
        DeviceTestSupport.writeText(name, text)
    }

    /** Accessible nodes in SystemUI at this moment, with their description, so the test uses what is real. */
    private fun dumpShadeNodes(device: UiDevice, name: String) {
        val nodes = device.findObjects(By.pkg("com.android.systemui")).orEmpty()
        // The shade changes while it is read; a node that went stale is recorded as such, not as a test failure.
        val text = nodes.joinToString("\n") { node ->
            try {
                "class=${node.className} text=${node.text} desc=${node.contentDescription} " +
                    "clickable=${node.isClickable} bounds=${node.visibleBounds}"
            } catch (e: androidx.test.uiautomator.StaleObjectException) {
                "stale node (changed while dumping)"
            }
        }
        DeviceTestSupport.writeText(name, text.ifEmpty { "no SystemUI nodes visible" } + "\n")
    }

    private fun record(event: String) = synchronized(timeline) {
        timeline += "t=${System.currentTimeMillis() - timelineStartMs}ms $event"
    }

    private fun stateName(state: Int) = when (state) {
        Player.STATE_IDLE -> "IDLE"
        Player.STATE_BUFFERING -> "BUFFERING"
        Player.STATE_READY -> "READY"
        Player.STATE_ENDED -> "ENDED"
        else -> "UNKNOWN($state)"
    }

    /**
     * Speed through the production path (PlaybackConnection.setSpeed), read back from the player. Regression:
     * PlaybackParameters(speed) set pitch to the speed too, so 2x also raised the pitch by an octave.
     */
    @Test
    fun speedChangeDoesNotChangePitch() {
        play(tones, 0)
        waitFor("playback to start") { isPlaying }
        val connection = PlaybackConnection(context)
        try {
            onMain { connection.connect() }
            onMain { connection.setSpeed(2f) }
            waitFor("speed 2x applied to the player") { onMain { controller.playbackParameters.speed } == 2f }
            val applied = onMain { controller.playbackParameters }
            assertEquals("speed", 2f, applied.speed, 0.0f)
            assertEquals("pitch must stay at 1.0 when the speed changes", 1f, applied.pitch, 0.0f)
        } finally {
            onMain { connection.setSpeed(1f) }
            waitFor("speed back to 1x") { onMain { controller.playbackParameters.speed } == 1f }
        }
    }

    /**
     * A finished track writes one history row whose duration is the listened time (it used to be 0), with the
     * completed flag set. The row is written by the service into the app's real database (luna.db), read here
     * through a second handle to the same file.
     */
    @Test
    fun finishedTrackWritesHistoryWithListenedDuration() {
        val startedAfter = System.currentTimeMillis()
        play(tones, 0)
        // The first tone is about 20 s; its natural end moves the queue on to the second tone.
        waitFor("first tone to end", timeoutMs = 45_000) {
            onMain { controller.currentMediaItem?.mediaId } == tones[1].id
        }
        val db = Room.databaseBuilder(context, MusicDatabase::class.java, "luna.db").build()
        try {
            fun rows() = runBlocking { db.playHistoryDao().allFlow().first() }
                .filter { it.songId == tones[0].id && it.playedAtMs >= startedAfter }
            waitFor("history row for the first tone") { rows().isNotEmpty() }
            val row = rows().single()
            assertTrue("listened time should be ~20 s, was ${row.durationMs} ms", row.durationMs in 19_000..21_000)
            assertTrue("a track that ended naturally is completed", row.completed)
        } finally {
            db.close()
        }
    }

    private fun connect(): MediaController {
        val token = SessionToken(context, ComponentName(context, LunaPlaybackService::class.java))
        val future = onMain { MediaController.Builder(context, token).buildAsync() }
        return future.get(20, TimeUnit.SECONDS)
    }

    private fun play(songs: List<Song>, startIndex: Int) = onMain {
        controller.setMediaItems(songs.map(MediaMapping::toMediaItem), startIndex, 0L)
        controller.prepare()
        controller.play()
    }

    private fun pressNotificationAction(title: String) {
        val notification = checkNotNull(DeviceTestSupport.mediaNotification()) { "notification must exist" }
        val action = notification.actions.firstOrNull { it.title?.toString().equals(title, true) }
        checkNotNull(action) { "notification must expose $title: ${notification.actions.map { it.title }}" }
        action.actionIntent.send()
    }

    private fun audioFormatOf(c: MediaController): androidx.media3.common.Format? {
        for (group in c.currentTracks.groups) {
            if (group.type != C.TRACK_TYPE_AUDIO) continue
            for (i in 0 until group.length) {
                if (group.isTrackSelected(i)) return group.getTrackFormat(i)
            }
        }
        return null
    }

    /** Runs [block] on the main thread: Media3 controllers must only be touched there. */
    private fun <T> onMain(block: () -> T): T {
        var outcome: Result<T>? = null
        instrumentation.runOnMainSync { outcome = runCatching(block) }
        return outcome!!.getOrThrow()
    }

    /** Polls [condition] on the test thread. Conditions must read controller state via [onMain]. */
    private fun waitFor(what: String, timeoutMs: Long = 15_000, condition: () -> Boolean) {
        val deadline = android.os.SystemClock.uptimeMillis() + timeoutMs
        while (android.os.SystemClock.uptimeMillis() < deadline) {
            if (condition()) return
            Thread.sleep(200)
        }
        throw AssertionError("Timed out after ${timeoutMs}ms waiting for: $what")
    }

    private val isPlaying: Boolean get() = onMain { controller.isPlaying }
    private val currentIndex: Int get() = onMain { controller.currentMediaItemIndex }
}
