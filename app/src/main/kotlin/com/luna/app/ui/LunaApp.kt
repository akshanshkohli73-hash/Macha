package com.luna.app.ui

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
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
    // The library column ends above the navigation bar (navigationBarsPadding, applied once, below). The
    // mini player floats over the bottom of the library and is padded above the bar by its own inset.
    // The clearance the library needs is therefore the distance from the column's bottom edge up to the
    // mini player's top edge, both measured from the same layout. It is zero when no track is loaded.
    val density = LocalDensity.current
    var columnBottomPx by remember { mutableFloatStateOf(0f) }
    var miniTopPx by remember { mutableFloatStateOf(0f) }
    val miniClearance = if (playback.nowPlaying.song != null) {
        with(density) { (columnBottomPx - miniTopPx).coerceAtLeast(0f).toDp() }
    } else {
        0.dp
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
                    .navigationBarsPadding()
                    .onGloballyPositioned { columnBottomPx = it.positionInRoot().y + it.size.height }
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
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .onGloballyPositioned { miniTopPx = it.positionInRoot().y },
            )
        }
    }
}
