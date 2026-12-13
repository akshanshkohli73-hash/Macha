package com.luna.core.data.repository

import com.luna.core.data.local.dao.AlbumDao
import com.luna.core.data.local.dao.ArtistDao
import com.luna.core.data.local.dao.PlayHistoryDao
import com.luna.core.data.local.dao.PlaylistDao
import com.luna.core.data.local.dao.SongDao
import com.luna.core.data.local.entity.PlayHistoryEntity
import com.luna.core.data.local.entity.PlaylistEntity
import com.luna.core.data.local.assemblePlaylists
import com.luna.core.data.local.toDomain
import com.luna.core.data.local.toEntity
import com.luna.core.domain.model.Album
import com.luna.core.domain.model.Artist
import com.luna.core.domain.model.Playlist
import com.luna.core.domain.model.PlaylistName
import com.luna.core.domain.model.Song
import com.luna.core.domain.repository.LibraryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LibraryRepositoryImpl @Inject constructor(
    private val songDao: SongDao,
    private val albumDao: AlbumDao,
    private val artistDao: ArtistDao,
    private val playlistDao: PlaylistDao,
    private val historyDao: PlayHistoryDao,
) : LibraryRepository {

    override fun songs(): Flow<List<Song>> =
        songDao.allFlow().map { list -> list.map { it.toDomain() } }

    override fun albums(): Flow<List<Album>> =
        albumDao.allFlow().map { list -> list.map { it.toDomain() } }

    override fun artists(): Flow<List<Artist>> =
        artistDao.allFlow().map { list -> list.map { it.toDomain() } }

    // Both tables are observed: a change to membership (add or remove a song) must re-emit too.
    override fun playlists(): Flow<List<Playlist>> =
        combine(playlistDao.allFlow(), playlistDao.membershipsFlow()) { rows, memberships ->
            assemblePlaylists(rows, memberships)
        }

    override fun likedSongs(): Flow<List<Song>> =
        songDao.likedFlow().map { list -> list.map { it.toDomain() } }

    override fun recentlyPlayed(limit: Int): Flow<List<Song>> =
        historyDao.allFlow().map { entries ->
            val ids = entries.asSequence().map { it.songId }.distinct().take(limit).toList()
            if (ids.isEmpty()) emptyList() else songDao.getByIds(ids)
                .associateBy { it.id }
                .let { byId -> ids.mapNotNull { byId[it]?.toDomain() } }
        }

    override fun mostPlayed(limit: Int): Flow<List<Song>> =
        songDao.allFlow().map { list ->
            list.filter { it.playCount > 0 }
                .sortedByDescending { it.playCount }
                .take(limit)
                .map { it.toDomain() }
        }

    override suspend fun getSong(id: String): Song? = songDao.getById(id)?.toDomain()

    override suspend fun upsertSong(song: Song) = songDao.upsert(song.toEntity())

    override suspend fun setLiked(songId: String, liked: Boolean) =
        songDao.setLiked(songId, liked)

    override suspend fun incrementPlayCount(songId: String) {
        songDao.incrementPlayCount(songId, System.currentTimeMillis())
    }

    override suspend fun recordPlay(songId: String, startedAtMs: Long, listenedMs: Long, completed: Boolean) {
        historyDao.insert(
            PlayHistoryEntity(
                songId = songId,
                playedAtMs = startedAtMs,
                durationMs = listenedMs.coerceAtLeast(0L),
                completed = completed,
            ),
        )
    }

    override fun playlist(playlistId: String): Flow<Playlist?> =
        playlists().map { list -> list.firstOrNull { it.id == playlistId } }

    /** Members in playlist order. A song row that is missing from the library is skipped, never shown blank. */
    override fun playlistSongs(playlistId: String): Flow<List<Song>> =
        combine(playlist(playlistId), songDao.allFlow()) { playlist, rows ->
            if (playlist == null) emptyList<Song>() else {
                val byId = rows.associateBy { it.id }
                playlist.songIds.mapNotNull { byId[it]?.toDomain() }
            }
        }

    override suspend fun createPlaylist(name: String, description: String): Playlist {
        val normalized = PlaylistName.normalize(name)
            ?: throw IllegalArgumentException("A playlist needs a name")
        val entity = PlaylistEntity(
            id = UUID.randomUUID().toString(),
            name = normalized,
            description = description.trim(),
            createdAt = System.currentTimeMillis(),
        )
        playlistDao.upsert(entity)
        return entity.toDomain(emptyList())
    }

    override suspend fun renamePlaylist(playlistId: String, name: String): Boolean {
        val normalized = PlaylistName.normalize(name) ?: return false
        playlistDao.rename(playlistId, normalized)
        return true
    }

    override suspend fun deletePlaylist(playlistId: String) = playlistDao.deletePlaylistCascade(playlistId)

    // A song appears in a playlist at most once. The DAO checks and inserts in one transaction, so a repeat add
    // is a no-op and never moves the song to the end.
    override suspend fun addToPlaylist(playlistId: String, songId: String) {
        playlistDao.addSongIfAbsent(playlistId, songId)
    }

    override suspend fun removeFromPlaylist(playlistId: String, songId: String) =
        playlistDao.removeSongAndRenumber(playlistId, songId)

    override suspend fun reorderPlaylist(playlistId: String, from: Int, to: Int) =
        playlistDao.moveSong(playlistId, from, to)
}
