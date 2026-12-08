package com.macha.core.lyrics.core.model

/** A single timed word for word-by-word (karaoke) highlighting. */
data class LyricWord(val timeMs: Long, val text: String)

/** One line (or word-timed line) of lyrics. */
data class LyricLine(
    val timeMs: Long,                 // -1 when the line is not time-anchored
    val text: String,
    val words: List<LyricWord> = emptyList(),
) {
    val isInstrumental: Boolean get() = text.isBlank() && words.isEmpty()
    val hasWordTiming: Boolean get() = words.isNotEmpty()
}

/**
 * A complete, parsed lyrics track. Pure data so it can be unit-tested and rendered by Compose
 * without any Android dependency.
 */
data class LyricTrack(
    val lines: List<LyricLine>,
    val offsetMs: Long = 0L,
    val metadata: Map<String, String> = emptyMap(),
    val source: String = "local",
) {
    /** True when at least one line is time-anchored. */
    val isSynced: Boolean get() = lines.any { it.timeMs >= 0 }

    fun withOffset(additionalMs: Long): LyricTrack = copy(offsetMs = offsetMs + additionalMs)

    /** Index of the active line at [playbackMs], or -1 if none. Respects the user offset. */
    fun lineIndexAt(playbackMs: Long): Int {
        val t = playbackMs - offsetMs
        var idx = -1
        for (i in lines.indices) {
            val lt = lines[i].timeMs
            if (lt < 0) continue
            if (lt <= t) idx = i else break
        }
        return idx
    }

    /** Index of the active word within [line], or -1. */
    fun wordIndexAt(lineIndex: Int, playbackMs: Long): Int {
        if (lineIndex < 0 || lineIndex >= lines.size) return -1
        val line = lines[lineIndex]
        if (!line.hasWordTiming) return -1
        val t = playbackMs - offsetMs
        var idx = -1
        for (i in line.words.indices) {
            if (line.words[i].timeMs <= t) idx = i else break
        }
        return idx
    }

    /** Plain, un-timed text (for search / accessibility / sharing). */
    fun plainText(): String = lines.joinToString("\n") { it.text }
}
