package com.luna.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luna.core.data.settings.ThemeSettingsStore
import com.luna.core.domain.model.ThemeMode
import com.luna.core.playback.PlaybackConnection
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Supplies the theme inputs to the app root: the saved [ThemeMode] and the current track's artwork.
 *
 * Read-only with respect to playback. It observes [PlaybackConnection.state] for the artwork URI and
 * never sends a command. The artwork is only used in ARTWORK mode, so the other modes do no work.
 */
@HiltViewModel
class ThemeViewModel @Inject constructor(
    private val store: ThemeSettingsStore,
    playback: PlaybackConnection,
) : ViewModel() {

    /** The saved theme, or null until it has loaded. MainActivity holds the splash until then. */
    val mode: StateFlow<ThemeMode?> = store.mode
        .map<ThemeMode, ThemeMode?> { it }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Artwork URI of the current track, or null when nothing is playing. */
    val artworkUri: StateFlow<String?> = playback.state
        .map { it.nowPlaying.song?.artworkUri }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Saves a theme choice. Called by the Settings Appearance selector. The app applies it at once. */
    fun setMode(mode: ThemeMode) {
        viewModelScope.launch { store.writeMode(mode) }
    }
}
