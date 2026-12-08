package com.macha.core.lyrics.provider

import com.macha.core.domain.model.Song

/** Raw lyrics as delivered by a provider, before parsing. */
data class ProviderLyrics(
    /** LRC text with [mm:ss.xx] timestamps, or null when the provider only has unsynced text. */
    val syncedLrc: String?,
    /** Unsynced plain text, used when no timestamps are available. */
    val plainText: String?,
    val providerId: String,
)

/**
 * A lyrics source. Providers are tried in order; the first that returns usable lyrics wins.
 * Implementations must never throw for "not found" — return null — and must surface transport
 * failures as exceptions so the repository can report them accurately.
 */
interface LyricsProvider {
    val id: String

    /** True for providers that send track metadata over the network. */
    val isRemote: Boolean

    suspend fun fetch(song: Song): ProviderLyrics?
}
