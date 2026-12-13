package com.luna.core.data.local

import com.luna.core.data.local.entity.SongEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class UserSongStateTest {

    private val fresh = SongEntity(id = "7", title = "New title", artist = "Artist", uri = "content://7")

    @Test
    fun rescanKeepsLikeAndPlayCounts() {
        val stored = SongUserState(id = "7", liked = true, playCount = 12, lastPlayedMs = 999L)
        val merged = fresh.keepUserState(stored)
        assertEquals(true, merged.liked)
        assertEquals(12, merged.playCount)
        assertEquals(999L, merged.lastPlayedMs)
    }

    @Test
    fun rescanTakesMetadataFromTheFreshScan() {
        val stored = SongUserState(id = "7", liked = false, playCount = 0, lastPlayedMs = 0L)
        assertEquals("New title", fresh.keepUserState(stored).title)
    }

    @Test
    fun newSongKeepsDefaults() {
        val merged = fresh.keepUserState(null)
        assertEquals(false, merged.liked)
        assertEquals(0, merged.playCount)
    }
}
