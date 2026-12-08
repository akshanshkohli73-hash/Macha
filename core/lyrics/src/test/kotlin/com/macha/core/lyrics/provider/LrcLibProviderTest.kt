package com.macha.core.lyrics.provider

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LrcLibProviderTest {
    private val provider = LrcLibProvider()

    @Test
    fun `synced and plain lyrics are both carried through`() {
        val body = """{"id":1,"syncedLyrics":"[00:01.00]Hello","plainLyrics":"Hello"}"""
        val result = provider.parseResponse(body)!!
        assertEquals("[00:01.00]Hello", result.syncedLrc)
        assertEquals("Hello", result.plainText)
        assertEquals("lrclib", result.providerId)
    }

    @Test
    fun `plain-only response has no synced lrc`() {
        val result = provider.parseResponse("""{"plainLyrics":"Just words"}""")!!
        assertNull(result.syncedLrc)
        assertEquals("Just words", result.plainText)
    }

    @Test
    fun `blank lyric fields yield null`() {
        assertNull(provider.parseResponse("""{"syncedLyrics":"  ","plainLyrics":""}"""))
    }

    @Test
    fun `malformed body yields null instead of throwing`() {
        assertNull(provider.parseResponse("<html>oops</html>"))
    }

    @Test
    fun `unknown fields are ignored`() {
        val result = provider.parseResponse("""{"trackName":"x","plainLyrics":"ok","instrumental":false}""")!!
        assertEquals("ok", result.plainText)
    }
}
