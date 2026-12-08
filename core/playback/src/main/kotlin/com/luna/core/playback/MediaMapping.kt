@file:OptIn(androidx.media3.common.util.UnstableApi::class)
package com.luna.core.playback

import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.luna.core.domain.model.Song

/**
 * Converts between the domain [Song] and Media3 [MediaItem]. The domain id is carried as the
 * mediaId so the service can always map a player item back to the library.
 */
object MediaMapping {
    private const val EXTRA_DURATION_MS = "luna.durationMs"
    private const val EXTRA_IS_LOCAL = "luna.isLocal"
    private const val EXTRA_SOURCE = "luna.source"

    fun toMediaItem(song: Song): MediaItem {
        val extras = Bundle().apply {
            putLong(EXTRA_DURATION_MS, song.durationMs)
            putBoolean(EXTRA_IS_LOCAL, song.isLocal)
            putString(EXTRA_SOURCE, song.source)
        }
        val metadata = MediaMetadata.Builder()
            .setTitle(song.title)
            .setArtist(song.artist)
            .setAlbumTitle(song.album)
            .setArtworkUri(song.artworkUri?.let(Uri::parse))
            .setExtras(extras)
            .build()
        return MediaItem.Builder()
            .setMediaId(song.id)
            .setUri(song.uri)
            .setMediaMetadata(metadata)
            .build()
    }

    /** Rebuilds the domain song from a player item. Fields the item does not carry default safely. */
    fun toSong(item: MediaItem): Song {
        val md = item.mediaMetadata
        val extras = md.extras
        return Song(
            id = item.mediaId,
            title = md.title?.toString().orEmpty(),
            artist = md.artist?.toString().orEmpty(),
            album = md.albumTitle?.toString(),
            durationMs = extras?.getLong(EXTRA_DURATION_MS, 0L) ?: 0L,
            artworkUri = md.artworkUri?.toString(),
            uri = item.localConfiguration?.uri?.toString().orEmpty(),
            source = extras?.getString(EXTRA_SOURCE, "local") ?: "local",
            isLocal = extras?.getBoolean(EXTRA_IS_LOCAL, true) ?: true,
        )
    }
}
