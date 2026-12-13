@file:OptIn(androidx.media3.common.util.UnstableApi::class)
package com.luna.core.playback

import android.content.ComponentName
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionToken
import com.luna.core.domain.model.NowPlaying
import com.luna.core.domain.model.RepeatMode
import com.luna.core.domain.model.Song
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** The format ExoPlayer actually decodes. Fields are null when the container does not report them. */
data class ActualAudioFormat(
    val mimeType: String?,
    val sampleRateHz: Int?,
    val bitrateKbps: Int?,
    val channelCount: Int?,
)

data class PlaybackUiState(
    val nowPlaying: NowPlaying = NowPlaying(),
    val audioFormat: ActualAudioFormat? = null,
    val speed: Float = 1f,
    val sleepTimerRemainingMs: Long? = null,
) {
    /** Read from [nowPlaying]; the single copy is refreshed from the Media3 controller, so it cannot drift. */
    val shuffle: Boolean get() = nowPlaying.shuffle
    val repeatMode: RepeatMode get() = nowPlaying.repeatMode
}

/**
 * UI-side handle to the playback service. All commands go through a [MediaController], so the
 * UI never owns the player. Commands issued before the controller connects are queued and run
 * once it is ready.
 */
@Singleton
class PlaybackConnection @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val pending = ArrayDeque<(MediaController) -> Unit>()
    private var future: com.google.common.util.concurrent.ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var tickerJob: kotlinx.coroutines.Job? = null

    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    fun connect() {
        if (future != null) return
        val token = SessionToken(context, ComponentName(context, LunaPlaybackService::class.java))
        val f = MediaController.Builder(context, token)
            .setListener(controllerListener)
            .buildAsync()
        future = f
        f.addListener({
            // A release() before the connection completed cancels the future; nothing is attached then.
            if (f.isCancelled) return@addListener
            val c = f.get()
            controller = c
            c.addListener(playerListener)
            refresh(c)
            startTicker()
            while (pending.isNotEmpty()) pending.removeFirst()(c)
        }, ContextCompat.getMainExecutor(context))
    }

    fun play(songs: List<Song>, startIndex: Int = 0) = withController { c ->
        if (songs.isEmpty()) return@withController
        c.setMediaItems(songs.map(MediaMapping::toMediaItem), startIndex.coerceIn(0, songs.lastIndex), 0L)
        c.prepare()
        c.play()
    }

    fun togglePlayPause() = withController { c ->
        if (c.isPlaying) c.pause() else if (c.playbackState == Player.STATE_IDLE) c.prepare().also { c.play() } else c.play()
    }

    fun next() = withController { it.seekToNextMediaItem() }
    fun previous() = withController { it.seekToPreviousMediaItem() }
    fun seekTo(positionMs: Long) = withController { it.seekTo(positionMs.coerceAtLeast(0L)) }
    fun seekToQueueItem(index: Int) = withController { it.seekTo(index, 0L) }

    fun setShuffle(enabled: Boolean) = withController { it.shuffleModeEnabled = enabled }

    fun setRepeat(mode: RepeatMode) = withController { it.repeatMode = repeatModeToPlayer(mode) }

    /**
     * Speed is a service-level setting: the service applies it, persists it and restores it on the next start.
     * The controller does not set [Player.setPlaybackParameters] itself, so a later restore cannot overwrite it.
     */
    fun setSpeed(speed: Float) = withController { c ->
        c.sendCustomCommand(
            LunaPlaybackService.SET_SPEED,
            android.os.Bundle().apply { putFloat(LunaPlaybackService.ARG_SPEED, speed) },
        )
    }

    fun addToQueue(song: Song) = withController { it.addMediaItem(MediaMapping.toMediaItem(song)) }

    fun playNext(song: Song) = withController {
        val at = (it.currentMediaItemIndex + 1).coerceAtMost(it.mediaItemCount)
        it.addMediaItem(at, MediaMapping.toMediaItem(song))
    }

    fun removeFromQueue(index: Int) = withController { c ->
        if (index in 0 until c.mediaItemCount) c.removeMediaItem(index)
    }

    fun moveInQueue(from: Int, to: Int) = withController { c ->
        if (from in 0 until c.mediaItemCount && to in 0 until c.mediaItemCount && from != to) {
            c.moveMediaItem(from, to)
        }
    }

    /** minutes <= 0 cancels the sleep timer. */
    fun setSleepTimer(minutes: Int) = withController { c ->
        c.sendCustomCommand(
            LunaPlaybackService.SET_SLEEP_TIMER,
            android.os.Bundle().apply { putInt(LunaPlaybackService.ARG_MINUTES, minutes) },
        )
    }

    private fun withController(block: (MediaController) -> Unit) {
        val c = controller
        if (c != null) block(c) else {
            connect()
            pending.addLast(block)
        }
    }

    /** Player-state updates for the controller-side snapshot. */
    private val playerListener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            (player as? MediaController)?.let { refresh(it) }
        }

        override fun onTracksChanged(tracks: Tracks) {
            _state.value = _state.value.copy(audioFormat = tracks.selectedAudioFormat())
        }
    }

    /** Controller-level callbacks, including custom commands broadcast by the session. */
    private val controllerListener = object : MediaController.Listener {
        override fun onCustomCommand(
            controller: MediaController,
            command: SessionCommand,
            args: android.os.Bundle,
        ): com.google.common.util.concurrent.ListenableFuture<androidx.media3.session.SessionResult> {
            if (command.customAction == LunaPlaybackService.SLEEP_STATE_ACTION) {
                val remaining = args.getLong(LunaPlaybackService.ARG_REMAINING_MS, -1L)
                _state.value = _state.value.copy(sleepTimerRemainingMs = if (remaining < 0) null else remaining)
            }
            return com.google.common.util.concurrent.Futures.immediateFuture(
                androidx.media3.session.SessionResult(androidx.media3.session.SessionResult.RESULT_SUCCESS),
            )
        }
    }

    /**
     * Releases the controller and clears the snapshot. Once nothing else is bound, the service is destroyed, which
     * is how a restart is exercised in tests. The next command or [connect] reconnects.
     */
    fun release() {
        tickerJob?.cancel()
        tickerJob = null
        controller?.let {
            it.removeListener(playerListener)
            it.release()
        }
        future?.let { if (!it.isDone) it.cancel(true) }
        controller = null
        future = null
        pending.clear()
        _state.value = PlaybackUiState()
    }

    private fun startTicker() {
        if (tickerJob?.isActive == true) return
        tickerJob = scope.launch {
            while (isActive) {
                controller?.let { if (it.isPlaying) refresh(it) }
                delay(500)
            }
        }
    }

    private fun refresh(c: MediaController) {
        val queue = (0 until c.mediaItemCount).map { MediaMapping.toSong(c.getMediaItemAt(it)) }
        val index = c.currentMediaItemIndex
        val current: MediaItem? = if (index >= 0) c.currentMediaItem else null
        val repeat = repeatModeFromPlayer(c.repeatMode)
        val nowPlaying = NowPlaying(
            song = current?.let(MediaMapping::toSong),
            isPlaying = c.isPlaying,
            positionMs = c.currentPosition.coerceAtLeast(0L),
            durationMs = c.duration.takeIf { it != C.TIME_UNSET && it > 0 } ?: 0L,
            repeatMode = repeat,
            shuffle = c.shuffleModeEnabled,
            queue = queue,
            queueIndex = index,
        )
        _state.value = _state.value.copy(nowPlaying = nowPlaying, speed = c.playbackParameters.speed)
    }

    private fun Tracks.selectedAudioFormat(): ActualAudioFormat? {
        for (group in groups) {
            if (group.type != C.TRACK_TYPE_AUDIO) continue
            for (i in 0 until group.length) {
                if (!group.isTrackSelected(i)) continue
                val f: Format = group.getTrackFormat(i)
                return ActualAudioFormat(
                    mimeType = f.sampleMimeType,
                    sampleRateHz = f.sampleRate.takeIf { it != Format.NO_VALUE },
                    bitrateKbps = f.bitrate.takeIf { it != Format.NO_VALUE }?.let { it / 1000 },
                    channelCount = f.channelCount.takeIf { it != Format.NO_VALUE },
                )
            }
        }
        return null
    }

    companion object {
        const val MIN_SPEED = 0.5f
        const val MAX_SPEED = 2.0f

        fun repeatModeToPlayer(mode: RepeatMode): Int = when (mode) {
            RepeatMode.OFF -> Player.REPEAT_MODE_OFF
            RepeatMode.ALL -> Player.REPEAT_MODE_ALL
            RepeatMode.ONE -> Player.REPEAT_MODE_ONE
        }

        fun repeatModeFromPlayer(mode: Int): RepeatMode = when (mode) {
            Player.REPEAT_MODE_ONE -> RepeatMode.ONE
            Player.REPEAT_MODE_ALL -> RepeatMode.ALL
            else -> RepeatMode.OFF
        }

        /**
         * Speed without pitch change. `PlaybackParameters(speed)` sets pitch to the same value as speed,
         * so a 2x speed would also play an octave higher. Pitch 1.0 keeps the pitch and lets Media3's
         * Sonic time-stretch change only the tempo.
         */
        fun playbackParametersFor(speed: Float): androidx.media3.common.PlaybackParameters =
            androidx.media3.common.PlaybackParameters(speed.coerceIn(MIN_SPEED, MAX_SPEED), 1f)
    }
}
