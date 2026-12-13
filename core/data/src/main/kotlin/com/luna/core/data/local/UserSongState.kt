package com.luna.core.data.local

import com.luna.core.data.local.entity.SongEntity

/** The user's own state for a song. A library rescan rewrites metadata and must not reset this. */
data class SongUserState(
    val id: String,
    val liked: Boolean,
    val playCount: Int,
    val lastPlayedMs: Long,
)

/**
 * Metadata from a fresh scan, with the user's state from the stored row carried over. Without this, a rescan
 * would write the default `liked = false` and `play_count = 0` for every song, which silently removes all likes.
 * A song that is not stored yet keeps the defaults.
 */
fun SongEntity.keepUserState(previous: SongUserState?): SongEntity =
    if (previous == null) this
    else copy(liked = previous.liked, playCount = previous.playCount, lastPlayedMs = previous.lastPlayedMs)
