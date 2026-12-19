package com.luna.core.domain.model

/**
 * The user-selectable themes in V1 (decision D-V1 and D-V2). Light and System are deliberately
 * absent: they are not offered until the owner decides (freeze §4.6, Q-8).
 */
enum class ThemeMode {
    /** The Macha dark palette. The default, and the fallback for every missing or invalid value. */
    MACHA_DARK,

    /** Macha dark with true black (#000000) background surfaces (D-V2, AC-V-05). */
    AMOLED_BLACK,

    /** Accent colours taken from the current artwork. Falls back to Macha dark when unavailable. */
    ARTWORK,
}

/**
 * Stores a [ThemeMode] as its enum name. Reading is total: a missing, blank, renamed or unknown
 * value decodes to [DEFAULT], so a stored value from a future or older build never breaks startup.
 */
object ThemeModeCodec {
    val DEFAULT: ThemeMode = ThemeMode.MACHA_DARK

    fun encode(mode: ThemeMode): String = mode.name

    fun decode(raw: String?): ThemeMode {
        if (raw.isNullOrBlank()) return DEFAULT
        return ThemeMode.entries.firstOrNull { it.name == raw } ?: DEFAULT
    }
}
