package com.macha.core.lyrics.core.parser

import com.macha.core.lyrics.core.model.LyricLine
import com.macha.core.lyrics.core.model.LyricTrack
import com.macha.core.lyrics.core.model.LyricWord

/**
 * Parses LRC (and enhanced/word-level LRC) lyrics into a [LyricTrack].
 *
 * Supported:
 *  - Standard line timestamps: `[mm:ss.xx]`
 *  - Multiple timestamps per line (repeat lines)
 *  - Enhanced word timing: `<mm:ss.xx>word` inside a line
 *  - Metadata tags: `[ar:...]`, `[ti:...]`, `[offset:-500]` (ms)
 *
 * Missing/failed lines degrade gracefully: lines without timestamps are still surfaced (unsynced),
 * and an empty document yields an empty, non-synced track rather than throwing.
 */
object LrcParser {

    private val TIME_TAG = Regex("""\[(\d{1,2}):(\d{1,2})(?:\.(\d{1,3}))?]""")
    private val WORD_TAG = Regex("""<(\d{1,2}):(\d{1,2})(?:\.(\d{1,3}))?>""")
    private val META = Regex("""\[([a-zA-Z]+):\s*(.*?)\s*]""")

    fun parse(lrc: String, source: String = "local"): LyricTrack {
        val lines = mutableListOf<LyricLine>()
        val metadata = mutableMapOf<String, String>()
        var offsetMs = 0L

        for (raw in lrc.lineSequence()) {
            if (raw.isBlank()) continue

            // Metadata (non-timestamp square brackets).
            val metaMatch = META.find(raw)
            if (metaMatch != null && !TIME_TAG.containsMatchIn(raw)) {
                val key = metaMatch.groupValues[1].lowercase()
                val value = metaMatch.groupValues[2]
                if (key == "offset") {
                    offsetMs = value.toLongOrNull() ?: 0L
                } else {
                    metadata[key] = value
                }
                continue
            }

            val timestamps = TIME_TAG.findAll(raw).map { toMs(it) }.toList()
            val textOnly = raw.replace(TIME_TAG, "").trim()

            if (timestamps.isEmpty()) {
                // Un-timed line (e.g. a header or plain lyrics block).
                lines += LyricLine(timeMs = -1, text = raw.trim())
                continue
            }

            val words = parseWords(textOnly)
            for (ts in timestamps) {
                lines += LyricLine(timeMs = ts, text = textOnly, words = words)
            }
        }

        lines.sortBy { it.timeMs }
        return LyricTrack(
            lines = lines,
            offsetMs = offsetMs,
            metadata = metadata,
            source = source,
        )
    }

    private fun parseWords(line: String): List<LyricWord> {
        if (!line.contains('<')) return emptyList()
        val words = mutableListOf<LyricWord>()
        val matches = WORD_TAG.findAll(line)
        val indices = matches.map { it.range.first }.toList()
        val tagList = matches.toList()
        for (i in tagList.indices) {
            val start = tagList[i].range.last + 1
            val end = if (i + 1 < indices.size) indices[i + 1] else line.length
            val text = line.substring(start, end)
            if (text.isNotBlank()) {
                words += LyricWord(timeMs = toMs(tagList[i]), text = text)
            }
        }
        return words
    }

    private fun toMs(m: MatchResult): Long {
        val min = m.groupValues[1].toLongOrNull() ?: 0L
        val sec = m.groupValues[2].toLongOrNull() ?: 0L
        val fracRaw = m.groupValues[3]
        val frac = when (fracRaw.length) {
            0 -> 0L
            1 -> fracRaw.toLongOrNull()?.times(100) ?: 0L
            2 -> fracRaw.toLongOrNull()?.times(10) ?: 0L
            else -> fracRaw.take(3).toLongOrNull() ?: 0L
        }
        return min * 60_000 + sec * 1000 + frac
    }
}
