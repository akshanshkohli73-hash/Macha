package com.macha.core.data.local

import com.macha.core.domain.model.Album
import com.macha.core.domain.model.Artist
import com.macha.core.domain.model.Playlist
import com.macha.core.domain.model.Song
import com.macha.core.data.local.entity.AlbumEntity
import com.macha.core.data.local.entity.ArtistEntity
import com.macha.core.data.local.entity.PlaylistEntity
import com.macha.core.data.local.entity.SongEntity

fun SongEntity.toDomain(): Song = Song(
    id = id, title = title, artist = artist, artistId = artistId, album = album,
    albumId = albumId, durationMs = durationMs, artworkUri = artworkUri, uri = uri,
    source = source, isLocal = isLocal, mimeType = mimeType, bitrateKbps = bitrateKbps,
    sampleRateHz = sampleRateHz, dateAdded = dateAdded, trackNumber = trackNumber,
    liked = liked, playCount = playCount, lastPlayedMs = lastPlayedMs,
)

fun Song.toEntity(): SongEntity = SongEntity(
    id = id, title = title, artist = artist, artistId = artistId, album = album,
    albumId = albumId, durationMs = durationMs, artworkUri = artworkUri, uri = uri,
    source = source, isLocal = isLocal, mimeType = mimeType, bitrateKbps = bitrateKbps,
    sampleRateHz = sampleRateHz, dateAdded = dateAdded, trackNumber = trackNumber,
    liked = liked, playCount = playCount, lastPlayedMs = lastPlayedMs,
)

fun AlbumEntity.toDomain(): Album = Album(id, title, artist, artistId, year, artworkUri, songCount)
fun Album.toEntity(): AlbumEntity = AlbumEntity(id, title, artist, artistId, year, artworkUri, songCount)

fun ArtistEntity.toDomain(): Artist = Artist(id, name, artworkUri, albumCount)
fun Artist.toEntity(): ArtistEntity = ArtistEntity(id, name, artworkUri, albumCount)

fun PlaylistEntity.toDomain(songIds: List<String>): Playlist =
    Playlist(id, name, description, artworkUri, songIds, isSmart, createdAt)
