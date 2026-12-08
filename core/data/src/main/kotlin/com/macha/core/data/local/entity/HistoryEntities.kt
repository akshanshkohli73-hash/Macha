package com.macha.core.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Append-only play-history log used by the on-device recommender & listening stats. */
@Entity(tableName = "play_history", indices = [Index("played_at_ms")])
data class PlayHistoryEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val rowId: Long = 0,
    @ColumnInfo(name = "song_id") val songId: String,
    @ColumnInfo(name = "played_at_ms") val playedAtMs: Long,
    @ColumnInfo(name = "duration_ms") val durationMs: Long,
    @ColumnInfo(name = "completed") val completed: Boolean,
)

/**
 * Persisted playback queue so playback survives process death / reboot. `song_ids` is an ordered,
 * comma-separated list (converter handles it).
 */
@Entity(tableName = "playback_queue")
data class QueueEntity(
    @PrimaryKey @ColumnInfo(name = "slot") val slot: Int = 0,
    @ColumnInfo(name = "song_ids") val songIds: List<String>,
    @ColumnInfo(name = "queue_index") val index: Int,
    @ColumnInfo(name = "repeat_mode") val repeatMode: String,
    @ColumnInfo(name = "shuffle") val shuffle: Boolean,
    @ColumnInfo(name = "position_ms") val positionMs: Long,
)
