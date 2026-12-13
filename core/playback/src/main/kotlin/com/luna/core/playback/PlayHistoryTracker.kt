package com.luna.core.playback

/** One finished play of one song, ready to be written to the history log. */
data class PlayRecord(
    val songId: String,
    val startedAtMs: Long,
    /** Milliseconds into the track when the play ended. Never larger than the track length when that is known. */
    val listenedMs: Long,
    /** True when the track ran to its end, either naturally or within [PlayHistoryTracker.END_TOLERANCE_MS]. */
    val completed: Boolean,
)

/**
 * Turns player events into one [PlayRecord] per play. Pure Kotlin so the rules are unit-tested on the JVM.
 *
 * A play begins with [begin] and ends with [end] (the track was left) or [endActive] (playback stopped,
 * the item was replaced, or the service is going away). [update] keeps the last known position so that
 * an end without an exact position still records something close to the truth.
 *
 * At most one play is open at a time. [begin] does nothing while a play is open.
 */
class PlayHistoryTracker(
    private val nowMs: () -> Long,
    private val write: (PlayRecord) -> Unit,
) {
    private class OpenPlay(
        val songId: String,
        val startedAtMs: Long,
        val durationMs: Long,
        var lastPositionMs: Long,
    )

    private var open: OpenPlay? = null

    val isOpen: Boolean get() = open != null

    /** Song of the open play, or null when none is open. */
    val openSongId: String? get() = open?.songId

    /** Opens a play for [songId]. Ignored while another play is open. [durationMs] 0 means unknown. */
    fun begin(songId: String, durationMs: Long) {
        if (open != null) return
        open = OpenPlay(songId, nowMs(), durationMs.coerceAtLeast(0L), lastPositionMs = 0L)
    }

    /** Remembers the position of the open play, for ends that carry no exact position. */
    fun update(positionMs: Long) {
        open?.let { it.lastPositionMs = positionMs.coerceAtLeast(0L) }
    }

    /**
     * Ends the open play if it is for [songId]. [positionMs] is the position within that track.
     * [naturalEnd] is true when the track was played to its end by the player.
     * Returns true if a record was written.
     */
    fun end(songId: String, positionMs: Long, naturalEnd: Boolean): Boolean {
        val play = open ?: return false
        if (play.songId != songId) return false
        return close(play, positionMs, naturalEnd)
    }

    /** Ends the open play whatever its song, using the last known position. */
    fun endActive(naturalEnd: Boolean, positionMs: Long? = null): Boolean {
        val play = open ?: return false
        return close(play, positionMs ?: play.lastPositionMs, naturalEnd)
    }

    private fun close(play: OpenPlay, positionMs: Long, naturalEnd: Boolean): Boolean {
        open = null
        val known = play.durationMs > 0
        val listened = positionMs.coerceAtLeast(0L).let { if (known) it.coerceAtMost(play.durationMs) else it }
        val completed = naturalEnd || (known && listened >= play.durationMs - END_TOLERANCE_MS)
        write(PlayRecord(play.songId, play.startedAtMs, listened, completed))
        return true
    }

    companion object {
        /** A play that stops within this many milliseconds of the end counts as completed. */
        const val END_TOLERANCE_MS = 1_000L
    }
}
