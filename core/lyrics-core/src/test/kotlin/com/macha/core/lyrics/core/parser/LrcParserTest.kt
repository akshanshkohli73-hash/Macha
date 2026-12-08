package com.macha.core.lyrics.core.parser

import com.macha.core.lyrics.core.model.LyricTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LrcParserTest {

    private val basic = """
        [ti:Demo Song]
        [ar:Test Artist]
        [00:01.00]First line of the song
        [00:05.50]Second line appears later
        [00:10.00]Final line
    """.trimIndent()

    @Test
    fun `parses standard LRC lines and metadata`() {
        val track = LrcParser.parse(basic)
        assertEquals("Demo Song", track.metadata["ti"])
        assertEquals("Test Artist", track.metadata["ar"])
        assertEquals(3, track.lines.size)
        assertEquals("First line of the song", track.lines[0].text)
        assertEquals(1000L, track.lines[0].timeMs)
        assertEquals(10550L, track.lines[1].timeMs)
    }

    @Test
    fun `track is synced and lineIndexAt works`() {
        val track = LrcParser.parse(basic)
        assertTrue(track.isSynced)
        assertEquals(0, track.lineIndexAt(1000L))
        assertEquals(1, track.lineIndexAt(6000L))
        assertEquals(2, track.lineIndexAt(10_000L))
        assertEquals(2, track.lineIndexAt(99_999L))
        assertEquals(-1, track.lineIndexAt(500L))
    }

    @Test
    fun `parses word-level enhanced LRC`() {
        val lrc = "[00:02.00]<00:02.00>Hello <00:02.50>world <00:03.00>again"
        val track = LrcParser.parse(lrc)
        assertEquals(1, track.lines.size)
        val line = track.lines[0]
        assertEquals(3, line.words.size)
        assertEquals("Hello ", line.words[0].text)
        assertEquals(2000L, line.words[0].timeMs)
        assertEquals(3000L, line.words[2].timeMs)
        assertTrue(line.hasWordTiming)
    }

    @Test
    fun `wordIndexAt tracks current word`() {
        val lrc = "[00:02.00]<00:02.00>Hello <00:02.50>world <00:03.00>again"
        val track = LrcParser.parse(lrc)
        assertEquals(0, track.wordIndexAt(0, 2000L))
        assertEquals(1, track.wordIndexAt(0, 2600L))
        assertEquals(2, track.wordIndexAt(0, 3500L))
    }

    @Test
    fun `offset metadata shifts timing`() {
        val lrc = "[offset:-500]\n[00:02.00]Shifted early"
        val track = LrcParser.parse(lrc)
        assertEquals(-500L, track.offsetMs)
        // At 1500ms real time, after -500 offset => 2000ms => line 0 active.
        assertEquals(0, track.lineIndexAt(1500L))
    }

    @Test
    fun `empty input yields non-synced empty track`() {
        val track: LyricTrack = LrcParser.parse("")
        assertFalse(track.isSynced)
        assertEquals(0, track.lines.size)
    }

    @Test
    fun `repeated timestamps create separate line entries`() {
        val lrc = "[00:01.00][00:30.00]Chorus repeat"
        val track = LrcParser.parse(lrc)
        assertEquals(2, track.lines.size)
        assertEquals(1000L, track.lines[0].timeMs)
        assertEquals(30_000L, track.lines[1].timeMs)
    }
}
