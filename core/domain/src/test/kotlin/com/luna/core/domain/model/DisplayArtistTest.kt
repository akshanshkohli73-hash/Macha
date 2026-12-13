package com.luna.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class DisplayArtistTest {
    private fun song(artist: String) = Song(id = "1", title = "t", artist = artist, uri = "u")

    @Test
    fun mediaStorePlaceholderBecomesUnknownArtist() {
        assertEquals("Unknown artist", song("<unknown>").displayArtist())
    }

    @Test
    fun blankArtistBecomesUnknownArtist() {
        assertEquals("Unknown artist", song("").displayArtist())
        assertEquals("Unknown artist", song("   ").displayArtist())
    }

    @Test
    fun realArtistIsShownTrimmed() {
        assertEquals("Aurora", song("  Aurora ").displayArtist())
    }

    @Test
    fun storedValueIsNotChanged() {
        val s = song("<unknown>")
        s.displayArtist()
        assertEquals("<unknown>", s.artist)
    }
}
