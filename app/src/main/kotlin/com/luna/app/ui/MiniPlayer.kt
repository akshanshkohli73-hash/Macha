package com.luna.app.ui

import com.luna.core.domain.model.displayArtist
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.luna.core.designsystem.components.LunaMiniPlayer
import com.luna.core.domain.model.NowPlaying

/**
 * App adapter: maps Luna playback state onto the design-system mini player. It renders nothing when
 * no track is loaded. Every control calls an existing playback function.
 */
@Composable
fun MiniPlayer(
    nowPlaying: NowPlaying,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    onOpen: (() -> Unit)? = null,
) {
    val song = nowPlaying.song ?: return
    LunaMiniPlayer(
        title = song.title,
        artist = song.displayArtist(),
        artwork = song.artworkUri,
        isPlaying = nowPlaying.isPlaying,
        progress = if (nowPlaying.durationMs > 0) {
            nowPlaying.positionMs.toFloat() / nowPlaying.durationMs
        } else {
            0f
        },
        canSkipPrevious = nowPlaying.previous != null,
        canSkipNext = nowPlaying.next != null,
        onPlayPause = onTogglePlayPause,
        onPrevious = onPrevious,
        onNext = onNext,
        modifier = modifier,
        onOpen = onOpen,
    )
}
