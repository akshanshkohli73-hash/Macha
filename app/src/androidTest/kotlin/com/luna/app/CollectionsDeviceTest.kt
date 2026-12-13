package com.luna.app

import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.filterToOne
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.luna.app.ui.CollectionTags
import com.luna.core.common.result.LunaResult
import com.luna.core.domain.model.Song
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit

/**
 * M2 through the real activity, real service and real database: likes from the song menu, the Liked tab, and the
 * whole playlist lifecycle (create, add, reorder, rename, delete). Every assertion reads the stored state
 * (the repository or the DAO), not only the screen. Screenshots are written to the evidence folder.
 */
@RunWith(AndroidJUnit4::class)
class CollectionsDeviceTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val context = DeviceTestSupport.context
    private val entry get() = EntryPointAccessors.fromApplication(context, LunaEntryPoint::class.java)
    private val library get() = entry.libraryRepository()
    private val sdk = Build.VERSION.SDK_INT
    private lateinit var tones: List<Song>

    companion object {
        @JvmStatic
        @BeforeClass
        fun grantAccess() = DeviceTestSupport.grantAppPermissions()
    }

    @Before
    fun seedTones() {
        tones = runBlocking {
            DeviceTestSupport.awaitToneFilesInMediaStore(expected = 2)
            val scanned = entry.mediaStoreScanner().scan()
            assertTrue("scan: $scanned", scanned is LunaResult.Success)
            library.songs().first()
        }.filter { it.title.startsWith(DeviceTestSupport.TONE_PREFIX) }.sortedBy { it.title }
        assertEquals(2, tones.size)
        rule.waitUntil(TimeUnit.SECONDS.toMillis(20)) { rule.onAllNodesWithText(tones[0].title).fetchSemanticsNodes().isNotEmpty() }
    }

    /** Leave the real database as found: no likes, no playlists. */
    @After
    fun cleanUp() = runBlocking {
        tones.forEach { library.setLiked(it.id, false) }
        library.playlists().first().forEach { library.deletePlaylist(it.id) }
    }

    @Test
    fun likeFromTheSongMenuAppearsOnTheLikedTab() {
        val song = tones[0]
        openTab("Library")
        rule.onNodeWithContentDescription("Actions for ${song.title}").performClick()
        rule.onNodeWithTag(CollectionTags.SongActions).assertIsDisplayed()
        rule.onNodeWithText("Add to Liked songs").performClick()
        waitForStored("song liked in the database") { runBlocking { library.getSong(song.id)?.liked == true } }

        rule.waitForIdle()
        pressBack()
        rule.waitForIdle()

        openTab("Liked")
        rule.onNodeWithText("Liked songs").assertIsDisplayed()
        rule.onAllNodesWithText(song.title).onFirst().assertIsDisplayed()
        DeviceTestSupport.screenshot("collections-liked-api$sdk")

        // Unlike from the Liked tab; the list must update from the database.
        rule.onNodeWithTag(CollectionTags.likeButton(song.id)).performClick()
        waitForStored("song unliked in the database") { runBlocking { library.getSong(song.id)?.liked == false } }
        rule.waitUntil(TimeUnit.SECONDS.toMillis(10)) {
            rule.onAllNodesWithText("No liked songs yet").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun likedTabShowsAnEmptyStateWhenNothingIsLiked() {
        openTab("Liked")
        rule.onNodeWithText("No liked songs yet").assertIsDisplayed()
        DeviceTestSupport.screenshot("collections-liked-empty-api$sdk")
    }

    /**
     * Likes and playlists are user data; a library rescan must not change them. The rescan runs the same
     * MediaStore scan as the app. Both the like flag and the playlist order must still be there afterwards.
     */
    @Test
    fun likesAndPlaylistOrderSurviveALibraryRescan() {
        val (first, second) = tones
        runBlocking {
            library.setLiked(first.id, true)
            val id = library.createPlaylist("Rescan check").id
            library.addToPlaylist(id, first.id)
            library.addToPlaylist(id, second.id)
            library.reorderPlaylist(id, 0, 1)
        }
        val scanned = runBlocking { entry.mediaStoreScanner().scan() }
        assertTrue("rescan: $scanned", scanned is LunaResult.Success)

        val liked = runBlocking { library.songs().first().single { it.id == first.id }.liked }
        assertTrue("like survives a rescan", liked)
        val id = runBlocking { library.playlists().first().single { it.name == "Rescan check" }.id }
        assertEquals(
            "playlist order survives a rescan",
            listOf(second.id, first.id),
            runBlocking { library.playlistSongs(id).first().map { it.id } },
        )
    }

    @Test
    fun playlistLifecycleCreateAddReorderRenameDelete() {
        val (first, second) = tones
        // Empty state first (the cleanup in @After leaves no playlists), then create from the same tab.
        openTab("Playlists")
        rule.onNodeWithText("No playlists yet").assertIsDisplayed()
        DeviceTestSupport.screenshot("collections-playlists-empty-api$sdk")
        rule.onNodeWithTag(CollectionTags.NewPlaylist).performClick()
        rule.onNodeWithTag("playlist-name-field").performTextInput("Road trip")
        rule.onNodeWithText("Create").performClick()
        waitForStored("playlist created") { runBlocking { library.playlists().first().any { it.name == "Road trip" } } }
        rule.onNodeWithText("Road trip").assertIsDisplayed()
        DeviceTestSupport.screenshot("collections-playlists-api$sdk")

        // Add both songs from their menus in the Library tab.
        addViaMenu(first, "Road trip")
        addViaMenu(second, "Road trip")
        val id = runBlocking { library.playlists().first().single { it.name == "Road trip" }.id }
        waitForStored("both songs in order") {
            runBlocking { library.playlistSongs(id).first().map { it.id } } == listOf(first.id, second.id)
        }

        // Open the playlist, move the first song down, and check the stored order.
        openTab("Playlists")
        rule.onNodeWithText("Road trip").performClick()
        // The detail loads from the database flow; wait for its first row to exist before acting on it.
        rule.waitUntil(TimeUnit.SECONDS.toMillis(15)) {
            rule.onAllNodesWithText(first.title).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onAllNodesWithText(first.title).onFirst().assertIsDisplayed()
        rule.onNodeWithContentDescription("Move ${first.title} down").performClick()
        waitForStored("reorder stored") {
            runBlocking { library.playlistSongs(id).first().map { it.id } } == listOf(second.id, first.id)
        }

        // Rename.
        rule.onNodeWithContentDescription("Rename playlist").performClick()
        rule.onNodeWithTag("playlist-name-field").performTextReplacement("Long drive")
        rule.onNodeWithText("Save").performClick()
        waitForStored("rename stored") { runBlocking { library.playlist(id).first()?.name == "Long drive" } }
        rule.onNodeWithText("Long drive").assertIsDisplayed()
        // Captured after the rename and the reorder have both been stored.
        rule.onAllNodesWithText(second.title).onFirst().assertIsDisplayed()
        DeviceTestSupport.screenshot("collections-detail-api$sdk")

        // Delete: the playlist goes, its songs stay in the library.
        rule.onNodeWithContentDescription("Delete playlist").performClick()
        rule.onNodeWithText("Delete").performClick()
        waitForStored("playlist deleted") { runBlocking { library.playlist(id).first() == null } }
        val stillInLibrary = runBlocking { library.songs().first().map { it.id } }
        assertTrue("deleting a playlist keeps its songs", first.id in stillInLibrary && second.id in stillInLibrary)
        rule.waitUntil(TimeUnit.SECONDS.toMillis(10)) {
            rule.onAllNodesWithText("No playlists yet").fetchSemanticsNodes().isNotEmpty()
        }
    }

    /** Opens the song's menu in the Library, picks the playlist, and closes the sheet. */
    private fun addViaMenu(song: Song, playlistName: String) {
        openTab("Library")
        rule.onNodeWithContentDescription("Actions for ${song.title}").performClick()
        rule.onNodeWithTag(CollectionTags.SongActions).assertIsDisplayed()
        rule.onNodeWithText(playlistName).performClick()
        pressBack()
        rule.waitForIdle()
    }

    /** Taps a bottom-navigation destination. The label also appears as a screen heading, so only the clickable one is used. */
    private fun openTab(label: String) {
        rule.onAllNodesWithText(label).filterToOne(hasClickAction()).performClick()
        rule.waitForIdle()
    }

    private fun pressBack() {
        androidx.test.uiautomator.UiDevice.getInstance(DeviceTestSupport.instrumentation).pressBack()
    }

    /** Waits for a stored state; the screen reacts through the same flows, so the database is the source of truth. */
    private fun waitForStored(what: String, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 15_000
        while (!condition()) {
            if (System.currentTimeMillis() > deadline) throw AssertionError("Timed out waiting for: $what")
            Thread.sleep(200)
        }
    }
}
