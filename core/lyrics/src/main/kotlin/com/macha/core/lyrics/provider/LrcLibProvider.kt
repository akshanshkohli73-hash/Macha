package com.macha.core.lyrics.provider

import com.macha.core.domain.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton

/**
 * LRCLIB (https://lrclib.net) lyrics provider — a public, community lyrics database with a
 * documented JSON API. This is an opt-in remote provider: track title, artist and album are sent
 * to the service, so the repository only calls it when the user has enabled online lyrics.
 *
 * Base URL and User-Agent come from build config so they can be changed without code edits.
 */
@Singleton
class LrcLibProvider @Inject constructor() : LyricsProvider {

    override val id: String = "lrclib"
    override val isRemote: Boolean = true

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun fetch(song: Song): ProviderLyrics? = withContext(Dispatchers.IO) {
        if (song.title.isBlank() || song.artist.isBlank()) return@withContext null
        val query = buildString {
            append("track_name=").append(enc(song.title))
            append("&artist_name=").append(enc(song.artist))
            song.album?.takeIf { it.isNotBlank() }?.let { append("&album_name=").append(enc(it)) }
            if (song.durationMs > 0) append("&duration=").append(song.durationMs / 1000)
        }
        val url = URL("${BASE_URL}/api/get?$query")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            requestMethod = "GET"
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Accept", "application/json")
        }
        try {
            when (conn.responseCode) {
                200 -> parseResponse(conn.inputStream.bufferedReader().use { it.readText() })
                404 -> null
                else -> throw IOException("LRCLIB responded ${conn.responseCode}")
            }
        } finally {
            conn.disconnect()
        }
    }

    /** Pure JSON → [ProviderLyrics] mapping, separated from I/O so it can be unit-tested. */
    fun parseResponse(body: String): ProviderLyrics? {
        val dto = runCatching { json.decodeFromString(LrcLibDto.serializer(), body) }.getOrNull() ?: return null
        val synced = dto.syncedLyrics?.takeIf { it.isNotBlank() }
        val plain = dto.plainLyrics?.takeIf { it.isNotBlank() }
        if (synced == null && plain == null) return null
        return ProviderLyrics(syncedLrc = synced, plainText = plain, providerId = id)
    }

    private fun enc(s: String): String = URLEncoder.encode(s, "UTF-8")

    @Serializable
    private data class LrcLibDto(
        val syncedLyrics: String? = null,
        val plainLyrics: String? = null,
    )

    private companion object {
        const val TIMEOUT_MS = 8_000
        val BASE_URL: String get() = com.macha.core.lyrics.BuildConfig.LYRICS_API_BASE
        val USER_AGENT: String get() = com.macha.core.lyrics.BuildConfig.LYRICS_USER_AGENT
    }
}
