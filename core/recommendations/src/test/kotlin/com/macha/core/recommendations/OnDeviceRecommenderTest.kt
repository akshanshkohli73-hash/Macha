package com.macha.core.recommendations

import com.macha.core.domain.model.Song
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private fun song(id: String, artist: String, playCount: Int = 0, lastPlayedMs: Long = 0) = Song(
    id = id, title = id, artist = artist, uri = "file:///$id", playCount = playCount, lastPlayedMs = lastPlayedMs,
)

class OnDeviceRecommenderTest {

    private val library = listOf(
        song("a1", "Aria"), song("a2", "Aria"),
        song("b1", "Bones"), song("b2", "Bones"),
        song("c1", "Cobalt"),
    )

    @Test
    fun `empty history returns discovery-boosted list`() {
        val recs = OnDeviceRecommender().recommend(emptyList(), library, 10)
        assertEquals(5, recs.size)
    }

    @Test
    fun `prefers artists the user listens to`() {
        val history = listOf(song("x", "Aria", playCount = 10, lastPlayedMs = 1000))
        val recs = OnDeviceRecommender().recommend(history, library, 2)
        assertTrue("recommendations lean toward artist Aria", recs.all { it.artist == "Aria" })
    }

    @Test
    fun `does not recommend recently played tracks`() {
        val history = listOf(
            song("a1", "Aria", playCount = 5, lastPlayedMs = 5000),
            song("a2", "Aria", playCount = 5, lastPlayedMs = 4000),
        )
        val recs = OnDeviceRecommender().recommend(history, library, 10)
        assertEquals(0, recs.count { it.id in setOf("a1", "a2") })
    }

    @Test
    fun `respects limit`() {
        val history = listOf(song("z", "Aria", playCount = 1, lastPlayedMs = 1))
        assertEquals(1, OnDeviceRecommender().recommend(history, library, 1).size)
    }

    @Test
    fun `suggestNext returns a not-recently-played track`() {
        val recent = listOf(song("a1", "Aria"), song("a2", "Aria"))
        val next = OnDeviceRecommender().suggestNext(recent, library)
        assertFalse(next?.id in setOf("a1", "a2"))
    }

    @Test
    fun `scoring rewards higher play count`() {
        val r = OnDeviceRecommender()
        val hist = listOf(
            song("h", "Aria", playCount = 50, lastPlayedMs = 100),
            song("h2", "Bones", playCount = 1, lastPlayedMs = 100),
        )
        val lib = listOf(song("a1", "Aria"), song("b1", "Bones"))
        val scored = r.score(lib, hist)
        val aria = scored.first { it.first.artist == "Aria" }.second
        val bones = scored.first { it.first.artist == "Bones" }.second
        assertTrue(aria > bones)
    }
}
