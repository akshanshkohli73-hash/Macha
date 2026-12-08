package com.macha.core.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "songs",
    indices = [Index("artist_id"), Index("album_id")],
)
data class SongEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "artist") val artist: String,
    @ColumnInfo(name = "artist_id") val artistId: String? = null,
    @ColumnInfo(name = "album") val album: String? = null,
    @ColumnInfo(name = "album_id") val albumId: String? = null,
    @ColumnInfo(name = "duration_ms") val durationMs: Long = 0,
    @ColumnInfo(name = "artwork_uri") val artworkUri: String? = null,
    @ColumnInfo(name = "uri") val uri: String,
    @ColumnInfo(name = "source") val source: String = "local",
    @ColumnInfo(name = "is_local") val isLocal: Boolean = true,
    @ColumnInfo(name = "mime_type") val mimeType: String? = null,
    @ColumnInfo(name = "bitrate_kbps") val bitrateKbps: Int? = null,
    @ColumnInfo(name = "sample_rate_hz") val sampleRateHz: Int? = null,
    @ColumnInfo(name = "date_added") val dateAdded: Long = 0,
    @ColumnInfo(name = "track_number") val trackNumber: Int? = null,
    @ColumnInfo(name = "liked") val liked: Boolean = false,
    @ColumnInfo(name = "play_count") val playCount: Int = 0,
    @ColumnInfo(name = "last_played_ms") val lastPlayedMs: Long = 0,
)

@Entity(tableName = "albums", indices = [Index("artist_id")])
data class AlbumEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "artist") val artist: String,
    @ColumnInfo(name = "artist_id") val artistId: String? = null,
    @ColumnInfo(name = "year") val year: Int? = null,
    @ColumnInfo(name = "artwork_uri") val artworkUri: String? = null,
    @ColumnInfo(name = "song_count") val songCount: Int = 0,
)

@Entity(tableName = "artists", indices = [Index("name")])
data class ArtistEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "artwork_uri") val artworkUri: String? = null,
    @ColumnInfo(name = "album_count") val albumCount: Int = 0,
)
