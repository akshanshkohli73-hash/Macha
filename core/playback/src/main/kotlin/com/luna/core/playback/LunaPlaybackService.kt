@file:OptIn(androidx.media3.common.util.UnstableApi::class)
package com.luna.core.playback

import android.os.Bundle
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionError
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.luna.core.audiodsp.DspController
import com.luna.core.audiodsp.EqStateCodec
import com.luna.core.data.settings.DspSettingsStore
import com.luna.core.data.settings.PlaybackSettingsStore
import com.luna.core.domain.repository.LibraryRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Owns the [ExoPlayer] and the [MediaSession]. Because the session lives in a foreground-capable
 * service, playback, notification and lock-screen controls keep working when the UI is closed.
 *
 * Audio focus and "becoming noisy" (unplug) are handled by ExoPlayer's audio attributes config.
 */
@AndroidEntryPoint
class LunaPlaybackService : MediaSessionService() {

    @Inject lateinit var dsp: DspController
    @Inject lateinit var queue: QueuePersistence
    @Inject lateinit var library: LibraryRepository
    @Inject lateinit var dspSettings: DspSettingsStore
    @Inject lateinit var playbackSettings: PlaybackSettingsStore

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val sleepTimer = SleepTimer()
    private var sleepJob: Job? = null
    private var saveJob: Job? = null
    private var player: ExoPlayer? = null
    private var session: MediaSession? = null

    // Not cancelled in onDestroy: the last history and EQ writes have to finish after the service has gone.
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * One history row per play, written when the play ends (see [PlayHistoryTracker]). Media3 does not fix the
     * order of onMediaItemTransition and onPositionDiscontinuity, so the rules below hold in either order:
     *  - a discontinuity that leaves the open track closes it with the exact position;
     *  - a replaced queue (PLAYLIST_CHANGED) closes the old play with the last known position;
     *  - a play begins when playback is actually running, not when the item is merely loaded.
     */
    private val history = PlayHistoryTracker(
        nowMs = { System.currentTimeMillis() },
        write = { r ->
            ioScope.launch { library.recordPlay(r.songId, r.startedAtMs, r.listenedMs, r.completed) }
        },
    )

    private val pendingPlayCount = PendingPlayCount()

    private fun countPlay(songId: String) {
        scope.launch { library.incrementPlayCount(songId) }
    }

    /** Set once the user has chosen a speed in this service run; a later restore must not override it. */
    private var speedSetByUser = false

    private val playerListener = object : Player.Listener {
        override fun onMediaItemTransition(mediaItem: androidx.media3.common.MediaItem?, reason: Int) {
            // A replaced queue (or a removed current item) always ends the open play, even when the new item has
            // the same id: its position restarts, so it is a new play. Track changes that move through the queue
            // (auto, seek, skip) are handled by onPositionDiscontinuity, which knows the exact position.
            if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED) {
                history.endActive(naturalEnd = false)
            }
            val id = mediaItem?.mediaId
            if (id != null) {
                // Restoring a saved queue loads its items paused; those loads are not plays until the user starts
                // them (PendingPlayCount), and each play is counted once.
                val playRequested = player?.playWhenReady == true
                pendingPlayCount.onTransition(id, reason, playRequested)?.let(::countPlay)
            }
            beginHistoryIfPlaying()
            persistNow()
        }

        override fun onPositionDiscontinuity(
            oldPosition: Player.PositionInfo,
            newPosition: Player.PositionInfo,
            reason: Int,
        ) {
            val natural = reason == Player.DISCONTINUITY_REASON_AUTO_TRANSITION
            val movedThroughQueue = natural || reason == Player.DISCONTINUITY_REASON_SEEK ||
                reason == Player.DISCONTINUITY_REASON_SKIP
            val changedTrack = oldPosition.mediaItemIndex != newPosition.mediaItemIndex ||
                oldPosition.mediaItem?.mediaId != newPosition.mediaItem?.mediaId || natural
            if (movedThroughQueue && changedTrack) {
                val oldId = oldPosition.mediaItem?.mediaId
                // Media3 may omit the item in a position; the open play is the track being left in that case.
                if (oldId != null) {
                    history.end(oldId, oldPosition.positionMs, naturalEnd = natural)
                } else {
                    history.endActive(naturalEnd = natural, positionMs = oldPosition.positionMs)
                }
                beginHistoryIfPlaying()
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_ENDED) {
                history.endActive(naturalEnd = true, positionMs = player?.currentPosition)
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isPlaying) {
                pendingPlayCount.onPlayStarted(player?.currentMediaItem?.mediaId)?.let(::countPlay)
                beginHistoryIfPlaying()
            } else {
                player?.let { history.update(it.currentPosition) }
            }
            persistNow()
        }
    }

    private fun beginHistoryIfPlaying() {
        val p = player ?: return
        if (!p.isPlaying) return
        val item = p.currentMediaItem ?: return
        history.begin(item.mediaId, MediaMapping.toSong(item).durationMs)
    }

    override fun onCreate() {
        super.onCreate()
        val exo = ExoPlayer.Builder(this, LunaRenderersFactory(this, dsp.processor))
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                /* handleAudioFocus = */ true,
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()
        exo.addListener(playerListener)
        player = exo
        // The notification's small icon is a dedicated monochrome glyph (ic_stat_luna), supplied as a bitmap so that
        // SystemUI never resolves it through this package's resources (see GlyphSmallIconProvider). The full-colour
        // launcher artwork must not be used: Android requires a single-colour alpha mask.
        setMediaNotificationProvider(
            GlyphSmallIconProvider(
                this,
                DefaultMediaNotificationProvider(this).apply {
                    setSmallIcon(R.drawable.ic_stat_luna)
                },
            ),
        )
        session = MediaSession.Builder(this, exo).setCallback(callback).build()

        scope.launch { queue.restore(exo) }
        // Speed: restore the saved value unless the user has already chosen one in this run.
        scope.launch {
            SpeedRestoreRule.speedToApply(playbackSettings.readSpeed(), speedSetByUser)?.let {
                exo.playbackParameters = PlaybackConnection.playbackParametersFor(it)
            }
        }
        // EQ: restore the saved state (a no-op once the user has changed something), then persist every change.
        scope.launch { dsp.restore(EqStateCodec.decode(dspSettings.read())) }
        dsp.onChange = { state -> ioScope.launch { dspSettings.write(EqStateCodec.encode(state)) } }
        saveJob = scope.launch {
            while (isActive) {
                delay(SAVE_INTERVAL_MS)
                if (exo.isPlaying) {
                    history.update(exo.currentPosition)
                    persistNow()
                }
            }
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session

    override fun onTaskRemoved(rootIntent: android.content.Intent?) {
        // Keep playing if active; otherwise stop so the service does not linger.
        val p = player
        if (p == null || !p.playWhenReady || p.mediaItemCount == 0) stopSelf()
    }

    override fun onDestroy() {
        player?.let {
            history.endActive(naturalEnd = false, positionMs = it.currentPosition)
            queue.save(it)
        }
        saveJob?.cancel()
        sleepJob?.cancel()
        scope.cancel()
        session?.release()
        session = null
        player?.removeListener(playerListener)
        player?.release()
        player = null
        super.onDestroy()
    }

    private fun persistNow() {
        player?.let { queue.save(it) }
    }

    private val callback = object : MediaSession.Callback {
        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
        ): MediaSession.ConnectionResult {
            // The service is exported so that system media controls, Bluetooth and assistants can control playback
            // through the standard commands. Luna's own custom commands (speed, sleep timer) are for this app only.
            val builder = MediaSession.ConnectionResult.DEFAULT_SESSION_AND_LIBRARY_COMMANDS.buildUpon()
            if (controller.packageName == packageName) builder.add(SET_SLEEP_TIMER).add(SET_SPEED)
            val commands = builder.build()
            return MediaSession.ConnectionResult.accept(commands, MediaSession.ConnectionResult.DEFAULT_PLAYER_COMMANDS)
        }

        override fun onCustomCommand(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
            customCommand: SessionCommand,
            args: Bundle,
        ): ListenableFuture<SessionResult> {
            if (controller.packageName != packageName) {
                return Futures.immediateFuture(SessionResult(SessionError.ERROR_NOT_SUPPORTED))
            }
            if (customCommand.customAction == SET_SPEED.customAction) {
                val speed = PlaybackConnection.playbackParametersFor(args.getFloat(ARG_SPEED, 1f)).speed
                speedSetByUser = true
                player?.playbackParameters = PlaybackConnection.playbackParametersFor(speed)
                ioScope.launch { playbackSettings.writeSpeed(speed) }
                return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
            }
            if (customCommand.customAction == SET_SLEEP_TIMER.customAction) {
                val minutes = args.getInt(ARG_MINUTES, 0)
                startSleepTimer(minutes)
                return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
            }
            return Futures.immediateFuture(SessionResult(SessionError.ERROR_NOT_SUPPORTED))
        }
    }

    /** minutes <= 0 cancels. Expiry pauses playback (it does not stop or kill the service). */
    private fun startSleepTimer(minutes: Int) {
        sleepJob?.cancel()
        sleepTimer.cancel()
        if (minutes <= 0) {
            broadcastSleepRemaining(null)
            return
        }
        val durationMs = minutes * 60_000L
        sleepTimer.start(durationMs, System.currentTimeMillis())
        sleepJob = scope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                if (sleepTimer.isExpired(now)) {
                    player?.pause()
                    sleepTimer.cancel()
                    broadcastSleepRemaining(null)
                    break
                }
                broadcastSleepRemaining(sleepTimer.remainingMs(now))
                delay(1_000)
            }
        }
    }

    private fun broadcastSleepRemaining(remainingMs: Long?) {
        val s = session ?: return
        val args = Bundle().apply { putLong(ARG_REMAINING_MS, remainingMs ?: -1L) }
        s.broadcastCustomCommand(SLEEP_STATE, args)
    }

    companion object {
        const val SAVE_INTERVAL_MS = 10_000L
        const val ARG_MINUTES = "minutes"
        const val ARG_REMAINING_MS = "remainingMs"
        const val ARG_SPEED = "speed"
        val SET_SPEED = SessionCommand("luna.SET_SPEED", Bundle.EMPTY)
        const val SLEEP_STATE_ACTION = "luna.SLEEP_STATE"
        val SET_SLEEP_TIMER = SessionCommand("luna.SET_SLEEP_TIMER", Bundle.EMPTY)
        val SLEEP_STATE = SessionCommand(SLEEP_STATE_ACTION, Bundle.EMPTY)
    }
}
