package com.macha.core.domain.model

enum class RepeatMode { OFF, ALL, ONE }

/** Reactive snapshot of the player, emitted to the UI via [kotlinx.coroutines.flow.StateFlow]. */
data class NowPlaying(
    val song: Song? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val shuffle: Boolean = false,
    val queue: List<Song> = emptyList(),
    val queueIndex: Int = -1,
) {
    val hasTrack: Boolean get() = song != null
    val next: Song? get() = queue.getOrNull(queueIndex + 1)
    val previous: Song? get() = queue.getOrNull(queueIndex - 1)
}

/** A single queued item with provenance so we can rebuild the queue after process death. */
data class QueueItem(
    val song: Song,
    val origin: QueueOrigin = QueueOrigin.EXPLICIT,
)

enum class QueueOrigin { EXPLICIT, RADIO, RECOMMENDED, HISTORY, SHUFFLE }
