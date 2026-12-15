package com.luna.app.ui

import com.luna.core.domain.model.RepeatMode
import com.luna.core.lyrics.core.model.LyricTrack

/**
 * Pure rules for the Now Playing screen. Kept free of Compose and Android types so the JVM tests cover them.
 */
object NowPlayingPolicy {

    /** Playback speeds offered as named steps (A5/§5: speed is chosen from steps, not a slider). */
    val SpeedSteps: List<Float> = listOf(0.75f, 1f, 1.25f, 1.5f, 2f)

    /** Two columns at 600 dp and wider, and in landscape (V1_UI_ARCHITECTURE §5.4). */
    fun useTwoColumns(widthDp: Float, heightDp: Float): Boolean =
        widthDp >= 600f || widthDp > heightDp

    /** Off -> all -> one -> off. */
    fun nextRepeat(mode: RepeatMode): RepeatMode = when (mode) {
        RepeatMode.OFF -> RepeatMode.ALL
        RepeatMode.ALL -> RepeatMode.ONE
        RepeatMode.ONE -> RepeatMode.OFF
    }

    /** Formats a position for display: m:ss, or h:mm:ss from one hour. Negative values show as 0:00. */
    fun formatTime(ms: Long): String {
        val totalSeconds = (ms.coerceAtLeast(0L) / 1000L)
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) {
            "%d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            "%d:%02d".format(minutes, seconds)
        }
    }

    /** Position of the seek bar as a fraction, 0 when the duration is unknown. */
    fun seekFraction(positionMs: Long, durationMs: Long): Float =
        if (durationMs <= 0L) 0f else (positionMs.toFloat() / durationMs).coerceIn(0f, 1f)

    /** Label for a speed step, such as "1x" or "1.25x". */
    fun speedLabel(speed: Float): String {
        val text = if (speed % 1f == 0f) speed.toInt().toString() else speed.toString()
        return "${text}x"
    }
}

/** What the lyrics tab shows. [Ready] is either time-synced or plain text, decided by [LyricTrack.isSynced]. */
sealed interface LyricsUiState {
    data object Idle : LyricsUiState
    data object Loading : LyricsUiState
    data class Ready(val track: LyricTrack) : LyricsUiState
    /** No lyrics stored on this device. Remote lookup is not available in this build. */
    data object NotFound : LyricsUiState
    data class Failed(val message: String) : LyricsUiState
}
