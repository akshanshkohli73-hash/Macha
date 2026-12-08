package com.macha.core.domain.source

import com.macha.core.domain.model.Album
import com.macha.core.domain.model.Artist
import com.macha.core.domain.model.Playlist
import com.macha.core.domain.model.SearchResult
import com.macha.core.domain.model.Song

/**
 * Pluggable music provider boundary (the "Mochy pack" concept, re-implemented cleanly).
 *
 * v1 local-library source is planned for Milestone 8 (MediaStore scanner). An optional streaming source can be added
 * behind this interface **without forking the core** and **only** using supported, permitted APIs —
 * never bypassing auth, DRM, or access controls (see docs/COMPLIANCE.md).
 */
interface MusicSource {
    /** Stable identifier, e.g. "local", "youtube", "spotify". */
    val id: String

    /** Human label shown in settings. */
    val label: String

    /** Whether this source requires a user-supplied account/session. */
    val requiresAuth: Boolean get() = false

    suspend fun search(query: String, limit: Int = 20): List<SearchResult>

    /** Resolve a [Song] to a concrete playable URL. For local sources this is the file URI. */
    suspend fun resolve(song: Song): String

    suspend fun getAlbum(id: String): Album?
    suspend fun getArtist(id: String): Artist?
    suspend fun getPlaylist(id: String): Playlist?
}
