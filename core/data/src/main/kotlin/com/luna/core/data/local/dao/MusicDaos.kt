package com.luna.core.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.luna.core.data.local.entity.AlbumEntity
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

@Dao
interface PlaylistDao {
    @Upsert
    suspend fun upsert(playlist: PlaylistEntity)

    @Query("SELECT * FROM playlists ORDER BY created_at DESC")
    fun allFlow(): Flow<List<PlaylistEntity>>

    /** Every membership row in playlist order. Observed alongside [allFlow] so membership changes re-emit. */
    @Query("SELECT * FROM playlist_songs ORDER BY position ASC")
    fun membershipsFlow(): Flow<List<PlaylistSongEntity>>

    @Query("SELECT * FROM playlists WHERE id = :id")
    suspend fun getById(id: String): PlaylistEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSong(cross: PlaylistSongEntity)

    @Query("DELETE FROM playlist_songs WHERE playlist_id = :playlistId AND song_id = :songId")
    suspend fun removeSong(playlistId: String, songId: String)

    @Query("SELECT song_id FROM playlist_songs WHERE playlist_id = :playlistId ORDER BY position ASC")
    suspend fun songIdsFor(playlistId: String): List<String>

    @Query("UPDATE playlist_songs SET position = :position WHERE playlist_id = :playlistId AND song_id = :songId")
    suspend fun updatePosition(playlistId: String, songId: String, position: Int)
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
