package com.luna.core.data.repository

import com.luna.core.data.local.dao.AlbumDao
import com.luna.core.data.local.dao.ArtistDao
import com.luna.core.data.local.dao.PlayHistoryDao
import com.luna.core.data.local.dao.PlaylistDao
import com.luna.core.data.local.dao.SongDao
import com.luna.core.data.local.entity.PlayHistoryEntity
import com.luna.core.data.local.entity.PlaylistEntity
import com.luna.core.data.local.entity.PlaylistSongEntity
import com.luna.core.data.local.assemblePlaylists
import com.luna.core.data.local.toDomain
import com.luna.core.data.local.toEntity
import com.luna.core.domain.model.Album
import com.luna.core.domain.model.Artist
import com.luna.core.domain.model.Playlist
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

    override suspend fun createPlaylist(name: String, description: String): Playlist {
        val entity = PlaylistEntity(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            description = description.trim(),
            createdAt = System.currentTimeMillis(),
        )
        playlistDao.upsert(entity)
        return entity.toDomain(emptyList())
    }

    override suspend fun addToPlaylist(playlistId: String, songId: String) {
        // insertSong REPLACEs on the composite key (playlist_id, song_id), so adding a song that is already
        // present would move it to the end. A song appears in a playlist at most once, so a repeat add is a no-op.
        val current = playlistDao.songIdsFor(playlistId)
        if (songId in current) return
        playlistDao.insertSong(PlaylistSongEntity(playlistId, songId, current.size))
    }

    override suspend fun removeFromPlaylist(playlistId: String, songId: String) {
        playlistDao.removeSong(playlistId, songId)
        // Re-densify positions so reorder indices stay contiguous.
        playlistDao.songIdsFor(playlistId).forEachIndexed { index, id ->
            playlistDao.updatePosition(playlistId, id, index)
        }
    }

    override suspend fun reorderPlaylist(playlistId: String, from: Int, to: Int) {
        val ids = playlistDao.songIdsFor(playlistId).toMutableList()
        if (from !in ids.indices || to !in ids.indices || from == to) return
        val moved = ids.removeAt(from)
        ids.add(to, moved)
        ids.forEachIndexed { index, id -> playlistDao.updatePosition(playlistId, id, index) }
    }
}
