package com.luna.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeCodecTest {

    @Test
    fun `missing and blank values decode to the Macha dark default`() {
        assertEquals(ThemeMode.MACHA_DARK, ThemeModeCodec.decode(null))
        assertEquals(ThemeMode.MACHA_DARK, ThemeModeCodec.decode(""))
        assertEquals(ThemeMode.MACHA_DARK, ThemeModeCodec.decode("   "))
    }

    @Test
    fun `unknown, retired and differently cased values fall back to the default`() {
        // LIGHT and SYSTEM are not offered in V1, so a stored value of either must not select them.
        for (raw in listOf("LIGHT", "SYSTEM", "amoled_black", "Artwork", "DYNAMIC", "garbage")) {
            assertEquals("raw=$raw", ThemeMode.MACHA_DARK, ThemeModeCodec.decode(raw))
        }
    }

    @Test
    fun `every mode round-trips through its stored name`() {
        for (mode in ThemeMode.entries) {
            assertEquals(mode, ThemeModeCodec.decode(ThemeModeCodec.encode(mode)))
        }
    }

    @Test
    fun `the offered modes are exactly the three V1 themes`() {
        assertEquals(
            listOf("MACHA_DARK", "AMOLED_BLACK", "ARTWORK"),
            ThemeMode.entries.map { it.name },
        )
    }
}
