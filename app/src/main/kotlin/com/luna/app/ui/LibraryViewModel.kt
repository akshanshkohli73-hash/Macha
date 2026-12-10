package com.luna.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luna.core.common.result.LunaResult
import com.luna.core.data.scan.MediaStoreScanner
import com.luna.core.domain.model.Song
import com.luna.core.domain.repository.LibraryRepository
import com.luna.core.playback.PlaybackConnection
import com.luna.core.playback.PlaybackUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val library: LibraryRepository,
    private val scanner: MediaStoreScanner,
    private val playback: PlaybackConnection,
) : ViewModel() {

    val songs: StateFlow<List<Song>> = library.songs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val playbackState: StateFlow<PlaybackUiState> = playback.state

    private val _status = MutableStateFlow<String?>(null)
    val status: StateFlow<String?> = _status.asStateFlow()

    private val _scanning = MutableStateFlow(false)
    val scanning: StateFlow<Boolean> = _scanning.asStateFlow()

    init {
        playback.connect()
    }

    fun scanDevice() {
        if (_scanning.value) return
        _scanning.value = true
        viewModelScope.launch {
            _status.value = when (val result = scanner.scan()) {
                is LunaResult.Success -> "Found ${result.value} songs on this device"
                is LunaResult.Failure -> result.error.message
            }
            _scanning.value = false
        }
    }

    fun playFrom(songs: List<Song>, index: Int) = playback.play(songs, index)
    fun togglePlayPause() = playback.togglePlayPause()
    fun next() = playback.next()
    fun previous() = playback.previous()
}
