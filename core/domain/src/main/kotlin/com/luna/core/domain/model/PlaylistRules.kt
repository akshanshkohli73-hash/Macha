package com.luna.core.domain.model

/** Rules for playlist names. The UI uses the same function as the repository, so both agree. */
object PlaylistName {
    const val MAX_LENGTH = 80

    /** Trimmed name, cut to [MAX_LENGTH]; null when nothing but whitespace is left (such a name is not saved). */
    fun normalize(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        return trimmed.take(MAX_LENGTH)
    }
}

/**
 * Pure ordering rules for playlist membership. Positions are the list index, so every operation returns a complete
 * new order and the caller writes it back in one transaction.
 */
object PlaylistOrdering {

    /** The order with the item at [from] moved to [to]; null when the move is not valid or changes nothing. */
    fun move(ids: List<String>, from: Int, to: Int): List<String>? {
        if (from !in ids.indices || to !in ids.indices || from == to) return null
        val next = ids.toMutableList()
        val moved = next.removeAt(from)
        next.add(to, moved)
        return next
    }

    /** The order without [songId]. A song appears at most once, so one removal is enough. */
    fun remove(ids: List<String>, songId: String): List<String> = ids.filter { it != songId }

    /** The order with [songId] appended, or null when the song is already present (a repeat add changes nothing). */
    fun append(ids: List<String>, songId: String): List<String>? =
        if (songId in ids) null else ids + songId
}
