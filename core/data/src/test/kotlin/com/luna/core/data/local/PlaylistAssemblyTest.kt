package com.luna.core.data.local

import com.luna.core.data.local.entity.PlaylistEntity
import com.luna.core.data.local.entity.PlaylistSongEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class PlaylistAssemblyTest {

    private val rockList = PlaylistEntity(id = "p1", name = "Rock")
    private val emptyPlaylist = PlaylistEntity(id = "p2", name = "Empty")

    @Test
    fun `membership rows are grouped per playlist in position order`() {
        val memberships = listOf(
            PlaylistSongEntity("p1", "a", 0),
            PlaylistSongEntity("p1", "c", 1),
            PlaylistSongEntity("p1", "b", 2),
        )
        val result = assemblePlaylists(listOf(rockList, emptyPlaylist), memberships)
        assertEquals(listOf("a", "c", "b"), result[0].songIds)
        assertEquals(emptyList<String>(), result[1].songIds)
    }

    @Test
    fun `membership rows for unknown playlists are ignored`() {
        val result = assemblePlaylists(listOf(rockList), listOf(PlaylistSongEntity("gone", "x", 0)))
        assertEquals(listOf(emptyList<String>()), result.map { it.songIds })
    }

    @Test
    fun `removing a membership row changes the assembled playlist`() {
        val before = assemblePlaylists(listOf(rockList), listOf(PlaylistSongEntity("p1", "a", 0), PlaylistSongEntity("p1", "b", 1)))
        val after = assemblePlaylists(listOf(rockList), listOf(PlaylistSongEntity("p1", "b", 1)))
        assertEquals(listOf("a", "b"), before[0].songIds)
        assertEquals(listOf("b"), after[0].songIds)
    }
}
