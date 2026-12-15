package com.luna.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luna.core.common.result.LunaResult
import com.luna.core.domain.model.Song
import com.luna.core.domain.repository.LibraryRepository
import com.luna.core.lyrics.LyricsRepository
import com.luna.core.playback.PlaybackConnection
import com.luna.core.playback.PlaybackUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Feeds the Now Playing screen from the existing playback, library and lyrics APIs. Every action calls one of
 * those APIs; nothing is simulated here.
 */
@HiltViewModel
class NowPlayingViewModel @Inject constructor(
    private val playback: PlaybackConnection,
    private val library: LibraryRepository,
    private val lyrics: LyricsRepository,
) : ViewModel() {

    /** Full playback snapshot: the current track, queue, position, modes and speed. */
    val playbackState: StateFlow<PlaybackUiState> = playback.state

    /** Ids of liked songs. The like button reads from here, not from the playback snapshot, so it stays current. */
    val likedIds: StateFlow<Set<String>> = library.likedSongs()
        .map { songs -> songs.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    private val _lyrics = MutableStateFlow<LyricsUiState>(LyricsUiState.Idle)
    val lyricsState: StateFlow<LyricsUiState> = _lyrics.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var lyricsJob: Job? = null

    init {
        // Reload lyrics only when the current track changes, not on every position update.
        viewModelScope.launch {
            playback.state
                .map { it.nowPlaying.song }
                .distinctUntilChanged { old, new -> old?.id == new?.id }
                .collect { loadLyrics(it) }
        }
    }

    fun togglePlayPause() = playback.togglePlayPause()
    fun next() = playback.next()
    fun previous() = playback.previous()
    fun seekTo(positionMs: Long) = playback.seekTo(positionMs)
    fun seekToQueueItem(index: Int) = playback.seekToQueueItem(index)
    fun removeFromQueue(index: Int) = playback.removeFromQueue(index)
    fun setShuffle(enabled: Boolean) = playback.setShuffle(enabled)
    fun setRepeat(mode: com.luna.core.domain.model.RepeatMode) = playback.setRepeat(mode)
    fun setSpeed(speed: Float) = playback.setSpeed(speed)

    /** Sets the like state of [song] in the library. The UI reflects the change once the library flow emits. */
    fun setLiked(song: Song, liked: Boolean) {
        viewModelScope.launch {
            try {
                library.setLiked(song.id, liked)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = "Could not update like. Nothing was changed. (${e.message ?: e::class.java.simpleName})"
            }
        }
    }

    /** Retries lyrics for the current track after a failure. */
    fun retryLyrics() {
        loadLyrics(playback.state.value.nowPlaying.song)
    }

    fun dismissError() {
        _error.value = null
    }

    private fun loadLyrics(song: Song?) {
        lyricsJob?.cancel()
        if (song == null) {
            _lyrics.value = LyricsUiState.Idle
            return
        }
        _lyrics.value = LyricsUiState.Loading
        lyricsJob = viewModelScope.launch {
            // allowRemote = false: this build has no lyrics setting that enables remote providers.
            _lyrics.value = when (val result = lyrics.lyricsFor(song, allowRemote = false)) {
                is LunaResult.Success -> LyricsUiState.Ready(result.value)
                is LunaResult.Failure -> when (val error = result.error) {
                    is com.luna.core.common.result.LunaError.NotFound -> LyricsUiState.NotFound
                    else -> LyricsUiState.Failed(error.message)
                }
            }
        }
    }
}
