package com.luna.core.data.scan

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import com.luna.core.common.result.LunaError
import com.luna.core.common.result.LunaResult
import com.luna.core.data.local.dao.AlbumDao
import com.luna.core.data.local.dao.ArtistDao
import com.luna.core.data.local.dao.SongDao
import com.luna.core.data.local.entity.AlbumEntity
import com.luna.core.data.local.entity.ArtistEntity
import com.luna.core.data.local.entity.SongEntity
import com.luna.core.data.local.keepUserState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Reads audio files the user has on device via MediaStore and upserts them into the library.
 *
 * Only fields MediaStore reports are stored. Bitrate and sample rate are NOT available from
 * MediaStore, so they stay null rather than being guessed. Callers must hold READ_MEDIA_AUDIO
 * (API 33+) or READ_EXTERNAL_STORAGE (older) before calling [scan].
 */
@Singleton
class MediaStoreScanner @Inject constructor(
    @ApplicationContext private val context: Context,
    private val songDao: SongDao,
    private val albumDao: AlbumDao,
    private val artistDao: ArtistDao,
) {
    suspend fun scan(): LunaResult<Int> = withContext(Dispatchers.IO) {
        try {
            val songs = readSongs()
            // Read the stored user state first (chunked: SQLite limits the number of bound parameters).
            val previous = songs.map { it.id }.chunked(400)
                .flatMap { songDao.userStateFor(it) }
                .associateBy { it.id }
            songDao.upsertAll(songs.map { it.keepUserState(previous[it.id]) })
            val albums = songs.mapNotNull { s ->
                s.albumId?.let { AlbumEntity(it, s.album ?: "Unknown album", s.artist, s.artistId, null, s.artworkUri) }
            }.distinctBy { it.id }
            albums.forEach { albumDao.upsert(it) }
            val artists = songs.mapNotNull { s ->
                s.artistId?.let { ArtistEntity(it, s.artist, null, 0) }
            }.distinctBy { it.id }
            artists.forEach { artistDao.upsert(it) }
            LunaResult.success(songs.size)
        } catch (e: SecurityException) {
            LunaResult.failure(LunaError.AuthRequired("Audio permission is required to scan your library"))
        }
    }

    private fun readSongs(): List<SongEntity> {
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ARTIST_ID,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.TRACK,
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val out = ArrayList<SongEntity>()
        context.contentResolver.query(
            collection,
            projection,
            selection,
            null,
            "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC",
        )?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val artistIdCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST_ID)
            val albumCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val mimeCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
            val addedCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val trackCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)
            while (c.moveToNext()) {
                val id = c.getLong(idCol)
                val albumId = c.getLong(albumIdCol).toString()
                val artistId = c.getLong(artistIdCol).toString()
                val track = c.getInt(trackCol)
                out += SongEntity(
                    id = id.toString(),
                    title = c.getString(titleCol) ?: "Unknown title",
                    artist = c.getString(artistCol) ?: "Unknown artist",
                    artistId = artistId,
                    album = c.getString(albumCol),
                    albumId = albumId,
                    durationMs = c.getLong(durCol),
                    artworkUri = ContentUris.withAppendedId(ALBUM_ART_URI, c.getLong(albumIdCol)).toString(),
                    uri = ContentUris.withAppendedId(collection, id).toString(),
                    source = "local",
                    isLocal = true,
                    mimeType = c.getString(mimeCol),
                    dateAdded = c.getLong(addedCol) * 1000L,
                    trackNumber = if (track > 0) track % 1000 else null,
                )
            }
        }
        return out
    }

    private companion object {
        val ALBUM_ART_URI: Uri = Uri.parse("content://media/external/audio/albumart")
    }
}
