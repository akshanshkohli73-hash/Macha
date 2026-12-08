package com.macha.core.recommendations

import com.macha.core.domain.model.Song
import kotlin.math.pow

/**
 * On-device recommendation engine. Computes suggestions purely from the user's local listening
 * history — no network, no cloud profiling, no telemetry. (Echo's "Echo Brain" idea, re-implemented
 * as a transparent, testable scoring model.)
 */
interface RecommendationEngine {
    /** Recommend up to [limit] songs from [library] based on [history]. */
    fun recommend(history: List<Song>, library: List<Song>, limit: Int = 20): List<Song>

    /** Suggest a single next track to auto-inject after [recentlyPlayed]. Returns null if none. */
    fun suggestNext(recentlyPlayed: List<Song>, library: List<Song>): Song?
}

data class RecommendationConfig(
    val artistWeight: Double = 3.0,
    val playCountWeight: Double = 1.0,
    val recencyWeight: Double = 2.0,
    val recencyHalfLifeDays: Double = 14.0,
    val discoveryBoost: Double = 0.15, // small reward for unplayed artists
)

class OnDeviceRecommender(
    private val config: RecommendationConfig = RecommendationConfig(),
) : RecommendationEngine {

    override fun recommend(history: List<Song>, library: List<Song>, limit: Int): List<Song> {
        if (library.isEmpty()) return emptyList()
        val scored = score(library, history)
            .filter { (song, _) -> !isRecentlyPlayed(song, history) }
            .sortedByDescending { it.second }
            .take(limit)
        return scored.map { it.first }
    }

    override fun suggestNext(recentlyPlayed: List<Song>, library: List<Song>): Song? {
        if (recentlyPlayed.isEmpty()) return library.randomOrNull()
        val candidates = library.filter { candidate ->
            candidate.id !in recentlyPlayed.map { it.id }.toSet()
        }
        return score(candidates, recentlyPlayed).maxByOrNull { it.second }?.first
    }

    /** Score every candidate against the affinity built from history. */
    internal fun score(candidates: List<Song>, history: List<Song>): List<Pair<Song, Double>> {
        if (history.isEmpty()) return candidates.map { it to config.discoveryBoost }

        val now = history.maxOf { it.lastPlayedMs }.coerceAtLeast(System.currentTimeMillis())
        val artistAffinity = mutableMapOf<String, Double>()
        val playedIds = mutableSetOf<String>()

        for (s in history) {
            playedIds += s.id
            val recency = recencyFactor(s.lastPlayedMs, now)
            val base = s.playCount * config.playCountWeight + recency * config.recencyWeight
            val key = s.artist.lowercase()
            artistAffinity[key] = (artistAffinity[key] ?: 0.0) + base
        }

        return candidates.map { song ->
            val artistScore = artistAffinity[song.artist.lowercase()] ?: 0.0
            var score = artistScore * config.artistWeight
            if (song.artist.lowercase() !in artistAffinity) score += config.discoveryBoost
            song to score
        }
    }

    private fun recencyFactor(lastPlayedMs: Long, now: Long): Double {
        val days = maxOf(0.0, (now - lastPlayedMs) / 86_400_000.0)
        return 0.5.pow(days / config.recencyHalfLifeDays)
    }

    private fun isRecentlyPlayed(song: Song, history: List<Song>): Boolean {
        val recent = history.sortedByDescending { it.lastPlayedMs }.take(10).map { it.id }.toSet()
        return song.id in recent
    }

    private fun List<Song>.randomOrNull() = if (isEmpty()) null else this[0]
}
