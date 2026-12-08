package com.macha.core.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Cached lyrics. `lyrics` is the raw LRC text (with word timing if available). `synced` marks
 * whether timestamps are present. We never store copyrighted lyrics longer than the provider's
 * terms allow; cache is keyed by song id and evictable.
 */
@Entity(tableName = "lyrics", indices = [Index("song_id")])
data class LyricsEntity(
    @PrimaryKey @ColumnInfo(name = "song_id") val songId: String,
    @ColumnInfo(name = "lyrics") val lyrics: String,
    @ColumnInfo(name = "synced") val synced: Boolean,
    @ColumnInfo(name = "provider") val provider: String,
    @ColumnInfo(name = "updated_at_ms") val updatedAtMs: Long,
)

/** Persisted equalizer profile (AutoEQ-style or custom). */
@Entity(tableName = "eq_profiles")
data class EqProfileEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "preamp_db") val preampDb: Double,
    @ColumnInfo(name = "bands_json") val bandsJson: String, // serialized EqBand list
    @ColumnInfo(name = "is_built_in") val isBuiltIn: Boolean = false,
)
