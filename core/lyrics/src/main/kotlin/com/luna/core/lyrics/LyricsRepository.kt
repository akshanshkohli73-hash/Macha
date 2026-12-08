package com.luna.core.lyrics

import com.luna.core.common.result.LunaError
import com.luna.core.common.result.LunaResult
import com.luna.core.data.local.dao.LyricsDao
import com.luna.core.data.local.entity.LyricsEntity
import com.luna.core.domain.model.Song
import com.luna.core.lyrics.core.model.LyricTrack
import com.luna.core.lyrics.core.parser.LrcParser
import com.luna.core.lyrics.provider.LyricsProvider
import com.luna.core.lyrics.provider.ProviderLyrics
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
    suspend fun lyricsFor(song: Song, allowRemote: Boolean): LunaResult<LyricTrack> {
        dao.get(song.id)?.let { cached ->
            return LunaResult.success(LrcParser.parse(cached.lyrics, source = cached.provider))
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
                return LunaResult.success(LrcParser.parse(raw, source = found.providerId))
            }
        }

        return when {
            networkFailure != null -> LunaResult.failure(LunaError.Network(networkFailure))
            else -> LunaResult.failure(LunaError.NotFound("No lyrics found for “${song.title}”"))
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
