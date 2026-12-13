package com.luna.core.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.luna.core.data.local.SongUserState
import com.luna.core.data.local.entity.AlbumEntity
import com.luna.core.domain.model.PlaylistOrdering
import com.luna.core.data.local.entity.ArtistEntity
import com.luna.core.data.local.entity.EqProfileEntity
import com.luna.core.data.local.entity.LyricsEntity
import com.luna.core.data.local.entity.PlayHistoryEntity
import com.luna.core.data.local.entity.PlaylistEntity
import com.luna.core.data.local.entity.PlaylistSongEntity
import com.luna.core.data.local.entity.QueueEntity
import com.luna.core.data.local.entity.SongEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {
    @Upsert
    suspend fun upsert(song: SongEntity)

    @Upsert
    suspend fun upsertAll(songs: List<SongEntity>)

    @Query("SELECT * FROM songs ORDER BY title COLLATE NOCASE ASC")
    fun allFlow(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE id = :id")
    suspend fun getById(id: String): SongEntity?

    @Query("SELECT * FROM songs WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<String>): List<SongEntity>

    @Query("SELECT * FROM songs WHERE liked = 1 ORDER BY title COLLATE NOCASE ASC")
    fun likedFlow(): Flow<List<SongEntity>>

    @Query("SELECT id, liked, play_count AS playCount, last_played_ms AS lastPlayedMs FROM songs WHERE id IN (:ids)")
    suspend fun userStateFor(ids: List<String>): List<SongUserState>

    @Query("UPDATE songs SET liked = :liked WHERE id = :id")
    suspend fun setLiked(id: String, liked: Boolean)

    @Query("UPDATE songs SET play_count = play_count + 1, last_played_ms = :ts WHERE id = :id")
    suspend fun incrementPlayCount(id: String, ts: Long)
}

@Dao
interface AlbumDao {
    @Upsert
    suspend fun upsert(album: AlbumEntity)

    @Query("SELECT * FROM albums ORDER BY title COLLATE NOCASE ASC")
    fun allFlow(): Flow<List<AlbumEntity>>

    @Query("SELECT * FROM albums WHERE id = :id")
    suspend fun getById(id: String): AlbumEntity?
}

@Dao
interface ArtistDao {
    @Upsert
    suspend fun upsert(artist: ArtistEntity)

    @Query("SELECT * FROM artists ORDER BY name COLLATE NOCASE ASC")
    fun allFlow(): Flow<List<ArtistEntity>>

    @Query("SELECT * FROM artists WHERE id = :id")
    suspend fun getById(id: String): ArtistEntity?
}

/**
 * Playlist access. An abstract class (not an interface) so that the multi-row changes below can be
 * `@Transaction`s: a membership change and the position rewrite that follows it commit together or not at all.
 */
@Dao
abstract class PlaylistDao {
    @Upsert
    abstract suspend fun upsert(playlist: PlaylistEntity)

    @Query("SELECT * FROM playlists ORDER BY created_at DESC")
    abstract fun allFlow(): Flow<List<PlaylistEntity>>

    /** Every membership row in playlist order. Observed alongside [allFlow] so membership changes re-emit. */
    @Query("SELECT * FROM playlist_songs ORDER BY position ASC")
    abstract fun membershipsFlow(): Flow<List<PlaylistSongEntity>>

    @Query("SELECT * FROM playlists WHERE id = :id")
    abstract suspend fun getById(id: String): PlaylistEntity?

    @Query("UPDATE playlists SET name = :name WHERE id = :id")
    abstract suspend fun rename(id: String, name: String)

    @Query("DELETE FROM playlist_songs WHERE playlist_id = :playlistId")
    abstract suspend fun deleteMemberships(playlistId: String)

    @Query("DELETE FROM playlists WHERE id = :id")
    abstract suspend fun deletePlaylistRow(id: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertMembership(cross: PlaylistSongEntity)

    @Query("DELETE FROM playlist_songs WHERE playlist_id = :playlistId AND song_id = :songId")
    abstract suspend fun removeMembership(playlistId: String, songId: String)

    @Query("SELECT song_id FROM playlist_songs WHERE playlist_id = :playlistId ORDER BY position ASC")
    abstract suspend fun songIdsFor(playlistId: String): List<String>

    @Query("UPDATE playlist_songs SET position = :position WHERE playlist_id = :playlistId AND song_id = :songId")
    abstract suspend fun updatePosition(playlistId: String, songId: String, position: Int)

    /** Appends [songId] unless it is already a member. Returns false for a repeat add. */
    @Transaction
    open suspend fun addSongIfAbsent(playlistId: String, songId: String): Boolean {
        val current = songIdsFor(playlistId)
        val next = PlaylistOrdering.append(current, songId) ?: return false
        insertMembership(PlaylistSongEntity(playlistId, songId, next.lastIndex))
        return true
    }

    /** Removes [songId] and renumbers the rest, so positions stay 0..n-1. */
    @Transaction
    open suspend fun removeSongAndRenumber(playlistId: String, songId: String) {
        removeMembership(playlistId, songId)
        PlaylistOrdering.remove(songIdsFor(playlistId), songId).forEachIndexed { index, id ->
            updatePosition(playlistId, id, index)
        }
    }

    /** Moves the song at [from] to [to] in one transaction. Invalid indices change nothing. */
    @Transaction
    open suspend fun moveSong(playlistId: String, from: Int, to: Int) {
        val next = PlaylistOrdering.move(songIdsFor(playlistId), from, to) ?: return
        next.forEachIndexed { index, id -> updatePosition(playlistId, id, index) }
    }

    /** Deletes the playlist and its memberships. Songs themselves are never deleted. */
    @Transaction
    open suspend fun deletePlaylistCascade(id: String) {
        deleteMemberships(id)
        deletePlaylistRow(id)
    }
}

@Dao
interface PlayHistoryDao {
    @Insert
    suspend fun insert(entry: PlayHistoryEntity)

    @Query("SELECT DISTINCT song_id FROM play_history ORDER BY played_at_ms DESC LIMIT :limit")
    suspend fun recentSongIds(limit: Int): List<String>

    @Query("SELECT * FROM play_history ORDER BY played_at_ms DESC")
    fun allFlow(): Flow<List<PlayHistoryEntity>>
}

@Dao
interface QueueDao {
    @Query("SELECT * FROM playback_queue WHERE slot = 0")
    suspend fun get(): QueueEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun set(queue: QueueEntity)
}

@Dao
interface LyricsDao {
    @Upsert
    suspend fun upsert(entity: LyricsEntity)

    @Query("SELECT * FROM lyrics WHERE song_id = :songId")
    suspend fun get(songId: String): LyricsEntity?
}

@Dao
interface EqProfileDao {
    @Upsert
    suspend fun upsert(entity: EqProfileEntity)

    @Query("SELECT * FROM eq_profiles")
    suspend fun getAll(): List<EqProfileEntity>

    @Query("SELECT * FROM eq_profiles WHERE id = :id")
    suspend fun get(id: String): EqProfileEntity?

    @Delete
    suspend fun delete(entity: EqProfileEntity)
}
