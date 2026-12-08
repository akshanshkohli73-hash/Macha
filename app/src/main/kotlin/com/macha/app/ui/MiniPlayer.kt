package com.macha.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.macha.core.designsystem.components.MachaArtwork
import com.macha.core.designsystem.theme.LocalMachaSpacing
import com.macha.core.designsystem.theme.MachaRadius
import com.macha.core.domain.model.NowPlaying

/** Persistent mini player. Shown only while a track is loaded; every control is wired to playback. */
@Composable
fun MiniPlayer(
    nowPlaying: NowPlaying,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val song = nowPlaying.song ?: return
    val spacing = LocalMachaSpacing.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = MachaRadius.Md, topEnd = MachaRadius.Md),
        tonalElevation = 0.dp,
    ) {
        Column {
            LinearProgressIndicator(
                progress = {
                    if (nowPlaying.durationMs > 0) {
                        (nowPlaying.positionMs.toFloat() / nowPlaying.durationMs).coerceIn(0f, 1f)
                    } else 0f
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.padding(horizontal = spacing.l, vertical = spacing.s),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MachaArtwork(
                    model = song.artworkUri,
                    contentDescription = null,
                    size = 44.dp,
                    fallbackIcon = Icons.Filled.MusicNote,
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = spacing.m),
                ) {
                    Text(song.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text(
                        song.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
                IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = if (nowPlaying.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (nowPlaying.isPlaying) "Pause" else "Play",
                    )
                }
                IconButton(
                    onClick = onNext,
                    enabled = nowPlaying.queueIndex < nowPlaying.queue.lastIndex,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(Icons.Filled.SkipNext, contentDescription = "Next track")
                }
            }
        }
    }
}
