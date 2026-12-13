package com.luna.app

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.luna.core.data.local.MusicDatabase
import com.luna.core.data.local.entity.SongEntity
import com.luna.core.data.repository.LibraryRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.runner.RunWith

/**
 * Likes, playlists and history against a real Room database (in memory, so each test starts empty).
 * Goes through [LibraryRepositoryImpl] over the real DAOs, so the queries and the repository rules are both tested.
 */
@RunWith(AndroidJUnit4::class)
class LibraryDaoDeviceTest {

    private lateinit var db: MusicDatabase
    private lateinit var library: LibraryRepositoryImpl

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, MusicDatabase::class.java).build()
        library = LibraryRepositoryImpl(
            db.songDao(), db.albumDao(), db.artistDao(), db.playlistDao(), db.playHistoryDao(),
        )
    }

    @After
    fun tearDown() = db.close()

    private fun song(id: String) = SongEntity(id = id, title = "Title $id", artist = "Artist", uri = "content://$id")

    private suspend fun seed(vararg ids: String) = ids.forEach { db.songDao().upsert(song(it)) }

    // ---- likes ----

    @Test
    fun likeAppearsInLikedSongsAndUnlikeRemovesIt() = runBlocking {
        seed("a", "b")
        library.setLiked("a", true)
        assertEquals(listOf("a"), library.likedSongs().first().map { it.id })

        library.setLiked("a", false)
        assertTrue(library.likedSongs().first().isEmpty())
    }

    @Test
    fun likeOnlyChangesTheLikedSong() = runBlocking {
        seed("a", "b")
        library.setLiked("b", true)
        assertEquals(listOf("b"), library.likedSongs().first().map { it.id })
        assertEquals(false, db.songDao().getById("a")?.liked)
    }

    // ---- playlists ----

    @Test
    fun songsKeepInsertionOrderAndPositionsStayDense() = runBlocking {
        seed("a", "b", "c")
        val pl = library.createPlaylist("Mix")
        library.addToPlaylist(pl.id, "a")
        library.addToPlaylist(pl.id, "b")
        library.addToPlaylist(pl.id, "c")
        assertEquals(listOf("a", "b", "c"), db.playlistDao().songIdsFor(pl.id))
    }

    @Test
    fun addingASongTwiceKeepsOneRowAndItsPlace() = runBlocking {
        // Regression: REPLACE on the composite key moved a re-added song to the end.
        seed("a", "b")
        val pl = library.createPlaylist("Mix")
        library.addToPlaylist(pl.id, "a")
        library.addToPlaylist(pl.id, "b")
        library.addToPlaylist(pl.id, "a")
        assertEquals(listOf("a", "b"), db.playlistDao().songIdsFor(pl.id))
    }

    @Test
    fun removingASongReindexesTheRest() = runBlocking {
        seed("a", "b", "c")
        val pl = library.createPlaylist("Mix")
        listOf("a", "b", "c").forEach { library.addToPlaylist(pl.id, it) }
        library.removeFromPlaylist(pl.id, "b")
        assertEquals(listOf("a", "c"), db.playlistDao().songIdsFor(pl.id))
        val positions = db.playlistDao().membershipsFlow().first()
            .filter { it.playlistId == pl.id }.map { it.position }
        assertEquals(listOf(0, 1), positions)
    }

    @Test
    fun reorderMovesTheSongAndPersists() = runBlocking {
        seed("a", "b", "c")
        val pl = library.createPlaylist("Mix")
        listOf("a", "b", "c").forEach { library.addToPlaylist(pl.id, it) }
        library.reorderPlaylist(pl.id, from = 2, to = 0)
        assertEquals(listOf("c", "a", "b"), db.playlistDao().songIdsFor(pl.id))
    }

    @Test
    fun playlistsFlowReflectsMembershipChanges() = runBlocking {
        seed("a", "b")
        val pl = library.createPlaylist("Mix")
        library.addToPlaylist(pl.id, "a")
        assertEquals(listOf("a"), library.playlists().first().single { it.id == pl.id }.songIds)
        library.addToPlaylist(pl.id, "b")
        assertEquals(listOf("a", "b"), library.playlists().first().single { it.id == pl.id }.songIds)
    }

    @Test
    fun removingFromOnePlaylistLeavesAnotherUnchanged() = runBlocking {
        seed("a", "b")
        val one = library.createPlaylist("One")
        val two = library.createPlaylist("Two")
        listOf(one.id, two.id).forEach { id -> listOf("a", "b").forEach { library.addToPlaylist(id, it) } }
        library.removeFromPlaylist(one.id, "a")
        assertEquals(listOf("b"), db.playlistDao().songIdsFor(one.id))
        assertEquals(listOf("a", "b"), db.playlistDao().songIdsFor(two.id))
    }

    // ---- history ----

    @Test
    fun aRecordedPlayKeepsItsListenedDurationAndCompletedFlag() = runBlocking {
        seed("a")
        library.recordPlay("a", startedAtMs = 1_000L, listenedMs = 45_000L, completed = false)
        library.recordPlay("a", startedAtMs = 2_000L, listenedMs = 200_000L, completed = true)
        val rows = db.playHistoryDao().allFlow().first().sortedBy { it.playedAtMs }
        assertEquals(2, rows.size)
        assertEquals(45_000L, rows[0].durationMs)
        assertFalse(rows[0].completed)
        assertEquals(200_000L, rows[1].durationMs)
        assertTrue(rows[1].completed)
    }

    @Test
    fun countingAPlayDoesNotWriteAHistoryRow() = runBlocking {
        // Regression: the play count used to write a zero-duration history row as well.
        seed("a")
        library.incrementPlayCount("a")
        assertEquals(1, db.songDao().getById("a")?.playCount)
        assertTrue(db.playHistoryDao().allFlow().first().isEmpty())
    }

    @Test
    fun recentlyPlayedIsNewestFirstAndDistinct() = runBlocking {
        seed("a", "b", "c")
        library.recordPlay("a", 1_000L, 10_000L, true)
        library.recordPlay("b", 2_000L, 10_000L, true)
        library.recordPlay("a", 3_000L, 10_000L, true)
        assertEquals(listOf("a", "b"), library.recentlyPlayed(10).first().map { it.id })
    }

    @Test
    fun mostPlayedRanksByPlayCount() = runBlocking {
        seed("a", "b")
        library.incrementPlayCount("b")
        library.incrementPlayCount("b")
        library.incrementPlayCount("a")
        assertEquals(listOf("b", "a"), library.mostPlayed(10).first().map { it.id })
    }
}
