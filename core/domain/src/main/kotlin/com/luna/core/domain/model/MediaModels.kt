package com.luna.core.domain.model

/** A single playable track. `uri` is always the concrete playable location (local path or stream). */
data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val artistId: String? = null,
    val album: String? = null,
    val albumId: String? = null,
    val durationMs: Long = 0,
    val artworkUri: String? = null,
    val uri: String,
    val source: String = "local",
    val isLocal: Boolean = true,
    val mimeType: String? = null,
    /** Actual bitrate reported by the media container/stream. NEVER fabricated. Null when unknown. */
    val bitrateKbps: Int? = null,
    val sampleRateHz: Int? = null,
    val dateAdded: Long = 0,
    val trackNumber: Int? = null,
    val liked: Boolean = false,
    val playCount: Int = 0,
    val lastPlayedMs: Long = 0,
)

data class Album(
    val id: String,
    val title: String,
    val artist: String,
    val artistId: String? = null,
    val year: Int? = null,
    val artworkUri: String? = null,
    val songCount: Int = 0,
)

data class Artist(
    val id: String,
    val name: String,
    val artworkUri: String? = null,
    val albumCount: Int = 0,
)

data class Playlist(
    val id: String,
    val name: String,
    val description: String = "",
    val artworkUri: String? = null,
    val songIds: List<String> = emptyList(),
    val isSmart: Boolean = false,
    val createdAt: Long = 0,
)

/** A unified search hit used by the discovery UI. */
sealed interface SearchResult {
    val key: String
    data class SongResult(val song: Song) : SearchResult {
        override val key get() = "song:${song.id}"
    }
    data class AlbumResult(val album: Album) : SearchResult {
        override val key get() = "album:${album.id}"
    }
    data class ArtistResult(val artist: Artist) : SearchResult {
        override val key get() = "artist:${artist.id}"
    }
    data class PlaylistResult(val playlist: Playlist) : SearchResult {
        override val key get() = "playlist:${playlist.id}"
    }
}

/**
 * The artist as a person reads it. MediaStore stores "<unknown>" for files without artist tags; that placeholder
 * is shown as "Unknown artist". The stored value is not changed, because lyrics lookup and recommendations use it.
 */
fun Song.displayArtist(): String =
    artist.trim().let { if (it.isEmpty() || it == "<unknown>") "Unknown artist" else it }
