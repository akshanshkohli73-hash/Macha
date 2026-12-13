package com.luna.core.domain.repository

import com.luna.core.domain.model.Album
import com.luna.core.domain.model.Artist
import com.luna.core.domain.model.Playlist
import com.luna.core.domain.model.Song
import kotlinx.coroutines.flow.Flow

/**
 * Library access boundary. Implemented in `:core:data` (Room + MediaStore). Pure interface so the
 * UI/domain can be tested against fakes.
 */
interface LibraryRepository {
    fun songs(): Flow<List<Song>>
    fun albums(): Flow<List<Album>>
    fun artists(): Flow<List<Artist>>
    fun playlists(): Flow<List<Playlist>>
    fun likedSongs(): Flow<List<Song>>
    fun recentlyPlayed(limit: Int = 25): Flow<List<Song>>
    fun mostPlayed(limit: Int = 25): Flow<List<Song>>

    suspend fun getSong(id: String): Song?
    suspend fun upsertSong(song: Song)
    suspend fun setLiked(songId: String, liked: Boolean)
    /** Counts a play when it starts. Does not write history; see [recordPlay]. */
    suspend fun incrementPlayCount(songId: String)

    /** Writes one history row when a play ends. [listenedMs] is the position reached in the track. */
    suspend fun recordPlay(songId: String, startedAtMs: Long, listenedMs: Long, completed: Boolean)

    /** One playlist, or null once it is deleted. Emits again when its name or members change. */
    fun playlist(playlistId: String): Flow<Playlist?>
    /** Members in playlist order. */
    fun playlistSongs(playlistId: String): Flow<List<Song>>

    /** Throws IllegalArgumentException when [name] is blank. */
    suspend fun createPlaylist(name: String, description: String = ""): Playlist
    /** Returns false (and changes nothing) when [name] is blank. */
    suspend fun renamePlaylist(playlistId: String, name: String): Boolean
    /** Removes the playlist and its memberships. Songs are kept. */
    suspend fun deletePlaylist(playlistId: String)
    /** A song already in the playlist is left where it is. */
    suspend fun addToPlaylist(playlistId: String, songId: String)
    suspend fun removeFromPlaylist(playlistId: String, songId: String)
    suspend fun reorderPlaylist(playlistId: String, from: Int, to: Int)
}
