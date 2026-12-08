package com.macha.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * Root shell. Currently a single Library destination with a persistent mini player. Further
 * destinations (Search, Home, Full player, Audio Lab) are added in later milestones; nothing here
 * is a placeholder.
 */
@Composable
fun MachaApp(viewModel: LibraryViewModel = hiltViewModel()) {
    val playback by viewModel.playbackState.collectAsState()
    Scaffold(
        bottomBar = {
            MiniPlayer(
                nowPlaying = playback.nowPlaying,
                onTogglePlayPause = viewModel::togglePlayPause,
                onNext = viewModel::next,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding),
        ) {
            LibraryScreen()
        }
    }
}
