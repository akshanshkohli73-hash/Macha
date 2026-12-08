package com.macha.core.lyrics

import com.macha.core.common.result.MachaError
import com.macha.core.common.result.MachaResult
import com.macha.core.data.local.dao.LyricsDao
import com.macha.core.data.local.entity.LyricsEntity
import com.macha.core.domain.model.Song
import com.macha.core.lyrics.core.model.LyricTrack
import com.macha.core.lyrics.core.parser.LrcParser
import com.macha.core.lyrics.provider.LyricsProvider
import com.macha.core.lyrics.provider.ProviderLyrics
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Resolves lyrics for a song: cache first, then providers in order. Successful results are cached
 * so repeat plays work offline. Remote providers run only when [allowRemote] is true.
 */
@Singleton
class LyricsRepository @Inject constructor(
    private val dao: LyricsDao,
    private val providers: Set<@JvmSuppressWildcards LyricsProvider>,
) {
    suspend fun lyricsFor(song: Song, allowRemote: Boolean): MachaResult<LyricTrack> {
        dao.get(song.id)?.let { cached ->
            return MachaResult.success(LrcParser.parse(cached.lyrics, source = cached.provider))
        }

        var networkFailure: String? = null
        for (provider in providers) {
            if (provider.isRemote && !allowRemote) continue
            val found: ProviderLyrics? = try {
                provider.fetch(song)
            } catch (e: IOException) {
                networkFailure = e.message ?: "network error"
                null
            }
            if (found != null) {
                val raw = found.syncedLrc ?: found.plainText ?: continue
                dao.upsert(
                    LyricsEntity(
                        songId = song.id,
                        lyrics = raw,
                        synced = found.syncedLrc != null,
                        provider = found.providerId,
                        updatedAtMs = System.currentTimeMillis(),
                    ),
                )
                return MachaResult.success(LrcParser.parse(raw, source = found.providerId))
            }
        }

        return when {
            networkFailure != null -> MachaResult.failure(MachaError.Network(networkFailure))
            else -> MachaResult.failure(MachaError.NotFound("No lyrics found for “${song.title}”"))
        }
    }

    /** Saves user-edited lyrics (manual sync / correction). Marked with provider "user". */
    suspend fun saveManualLyrics(songId: String, lrcText: String) {
        dao.upsert(
            LyricsEntity(
                songId = songId,
                lyrics = lrcText,
                synced = lrcText.contains(Regex("\\[\\d{1,2}:\\d{2}")),
                provider = "user",
                updatedAtMs = System.currentTimeMillis(),
            ),
        )
    }
}
