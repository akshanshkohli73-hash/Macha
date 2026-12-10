package com.luna.app.ui

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.luna.core.designsystem.components.LunaMiniPlayerHeight
import com.luna.core.designsystem.glass.GlassTierPolicy
import com.luna.core.designsystem.glass.LocalGlassTier
import com.luna.core.designsystem.glass.LocalHazeState
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze

/**
 * Root shell. A single Library destination with a floating glass mini player. The library is the
 * Haze source, so the mini player blurs the list scrolling behind it. Further destinations arrive
 * in later milestones; nothing here is a placeholder.
 */
@Composable
fun LunaApp(viewModel: LibraryViewModel = hiltViewModel()) {
    val playback by viewModel.playbackState.collectAsState()
    val hazeState = remember { HazeState() }
    // Chosen once per run: the API level does not change while the app is open.
    val tier = remember {
        GlassTierPolicy.tierFor(Build.VERSION.SDK_INT, reduceTransparency = false)
    }
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // Space the list must leave for the floating bar: bar height, its 8 dp top and bottom margins,
    // and the navigation bar. Without a track there is no bar, only the navigation bar.
    val miniClearance = if (playback.nowPlaying.song != null) {
        LunaMiniPlayerHeight + 16.dp + navBarBottom
    } else {
        navBarBottom
    }

    CompositionLocalProvider(
        LocalGlassTier provides tier,
        LocalHazeState provides hazeState,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .haze(hazeState),
            ) {
                LibraryScreen(bottomInset = miniClearance)
            }
            MiniPlayer(
                nowPlaying = playback.nowPlaying,
                onTogglePlayPause = viewModel::togglePlayPause,
                onPrevious = viewModel::previous,
                onNext = viewModel::next,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
    }
}
