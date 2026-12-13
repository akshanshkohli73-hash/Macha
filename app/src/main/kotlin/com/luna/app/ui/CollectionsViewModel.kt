package com.luna.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luna.core.domain.model.Playlist
import com.luna.core.domain.model.Song
import com.luna.core.domain.repository.LibraryRepository
import com.luna.core.playback.PlaybackConnection
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** What a playlist screen can show. [Loading] is the first state before the database answers. */
sealed interface PlaylistState {
    data object Loading : PlaylistState
    data object Missing : PlaylistState
    data class Ready(val playlist: Playlist, val songs: List<Song>) : PlaylistState
}

/**
 * Likes, playlists and their membership, for the Liked, Playlists and song-actions screens. Every value comes from
 * the repository flows, so the UI shows what is stored. A write that fails is reported through [error] and is
 * never shown as if it had succeeded.
 *
 * Lists are `null` until the first database emission (loading); an empty list means "nothing yet" (empty state).
 */
@HiltViewModel
class CollectionsViewModel @Inject constructor(
    private val library: LibraryRepository,
    private val playback: PlaybackConnection,
) : ViewModel() {

    val likedSongs: StateFlow<List<Song>?> = library.likedSongs()
        .stateIn<List<Song>?>(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val playlists: StateFlow<List<Playlist>?> = library.playlists()
        .stateIn<List<Playlist>?>(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun dismissError() {
        _error.value = null
    }

    /** One playlist with its songs in playlist order. Re-emits on rename, reorder, add or remove. */
    fun observePlaylist(playlistId: String): Flow<PlaylistState> =
        combine(library.playlist(playlistId), library.playlistSongs(playlistId)) { playlist, songs ->
            if (playlist == null) PlaylistState.Missing else PlaylistState.Ready(playlist, songs)
        }

    fun setLiked(song: Song, liked: Boolean) = write("update like") { library.setLiked(song.id, liked) }

    /** Creates a playlist and then runs [onCreated] with its id (for example, to add the song that asked). */
    fun createPlaylist(name: String, onCreated: (String) -> Unit = {}) = write("create playlist") {
        val created = library.createPlaylist(name)
        onCreated(created.id)
    }

    fun renamePlaylist(playlistId: String, name: String) = write("rename playlist") {
        library.renamePlaylist(playlistId, name)
    }

    fun deletePlaylist(playlistId: String) = write("delete playlist") { library.deletePlaylist(playlistId) }

    fun setMembership(playlistId: String, songId: String, inPlaylist: Boolean) = write("update playlist") {
        if (inPlaylist) library.removeFromPlaylist(playlistId, songId)
        else library.addToPlaylist(playlistId, songId)
    }

    fun removeFromPlaylist(playlistId: String, songId: String) = write("remove from playlist") {
        library.removeFromPlaylist(playlistId, songId)
    }

    fun movePlaylistSong(playlistId: String, from: Int, to: Int) = write("reorder playlist") {
        library.reorderPlaylist(playlistId, from, to)
    }

    fun playSongs(songs: List<Song>, index: Int) = playback.play(songs, index)

    private fun write(action: String, block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: Exception) {
                _error.value = "Could not $action. Nothing was changed. (${e.message ?: e::class.java.simpleName})"
            }
        }
    }
}
