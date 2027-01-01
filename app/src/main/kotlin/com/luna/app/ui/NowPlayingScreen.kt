package com.luna.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.luna.core.designsystem.components.LunaArtwork
import com.luna.core.designsystem.components.LunaEmptyState
import com.luna.core.designsystem.theme.LocalLunaSpacing
import com.luna.core.designsystem.theme.LocalReduceMotion
import com.luna.core.designsystem.theme.LunaRadius
import com.luna.core.domain.model.NowPlaying
import com.luna.core.domain.model.RepeatMode
import com.luna.core.domain.model.Song
import com.luna.core.domain.model.displayArtist
import com.luna.core.playback.PlaybackUiState

/** Test tag on the Now Playing root, so tests can scope queries to it (the Library stays composed underneath). */
const val NowPlayingTestTag = "now-playing-root"

/** Full-screen Now Playing (D-N1). Connected to the playback, library and lyrics APIs through [NowPlayingViewModel]. */
@Composable
fun NowPlayingRoute(
    onClose: () -> Unit,
    background: Color,
    viewModel: NowPlayingViewModel = hiltViewModel(),
) {
    val playback by viewModel.playbackState.collectAsState()
    val likedIds by viewModel.likedIds.collectAsState()
    val lyrics by viewModel.lyricsState.collectAsState()
    val error by viewModel.error.collectAsState()
    NowPlayingScreen(
        playback = playback,
        likedIds = likedIds,
        lyrics = lyrics,
        error = error,
        background = background,
        onClose = onClose,
        onTogglePlayPause = viewModel::togglePlayPause,
        onPrevious = viewModel::previous,
        onNext = viewModel::next,
        onSeek = viewModel::seekTo,
        onShuffle = viewModel::setShuffle,
        onRepeat = { viewModel.setRepeat(NowPlayingPolicy.nextRepeat(playback.nowPlaying.repeatMode)) },
        onSpeed = viewModel::setSpeed,
        onToggleLike = viewModel::setLiked,
        onSeekToQueueItem = viewModel::seekToQueueItem,
        onRemoveFromQueue = viewModel::removeFromQueue,
        onRetryLyrics = viewModel::retryLyrics,
        onDismissError = viewModel::dismissError,
    )
}

/**
 * Stateless Now Playing. Every control is passed in as a callback, so the screen shows only what the caller
 * provides and does nothing else.
 */
@Composable
fun NowPlayingScreen(
    playback: PlaybackUiState,
    likedIds: Set<String>,
    lyrics: LyricsUiState,
    error: String?,
    background: Color,
    onClose: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
    onShuffle: (Boolean) -> Unit,
    onRepeat: () -> Unit,
    onSpeed: (Float) -> Unit,
    onToggleLike: (Song, Boolean) -> Unit,
    onSeekToQueueItem: (Int) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onRetryLyrics: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalLunaSpacing.current
    val nowPlaying = playback.nowPlaying
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(background)
            .windowInsetsPadding(WindowInsets.systemBars)
            .padding(horizontal = spacing.l)
            // TEMPORARY DIAGNOSTIC PROBE: the colour this composition was given, readable from semantics.
            .semantics { contentDescription = "npprobe " + background.toArgb().toUInt().toString(16) }
            .testTag(NowPlayingTestTag),
    ) {
        TopBar(onClose = onClose)
        val song = nowPlaying.song
        if (song == null) {
            LunaEmptyState(
                icon = Icons.Filled.MusicNote,
                title = "Nothing playing",
                message = "Play a song from your library to see it here.",
                modifier = Modifier.fillMaxSize(),
            )
            return@Column
        }
        error?.let {
            ErrorBanner(message = it, onDismiss = onDismissError)
        }
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            // Read the constraints here: Row and Column scopes cannot reach this scope's maxWidth/maxHeight.
            val boxWidth = maxWidth
            val boxHeight = maxHeight
            val twoColumns = NowPlayingPolicy.useTwoColumns(boxWidth.value, boxHeight.value)
            val wideArt = (minOf(boxWidth, boxHeight) - 96.dp).coerceAtLeast(160.dp)
            val phoneArt = minOf(boxWidth - 48.dp, boxHeight * 0.25f).coerceAtLeast(140.dp)
            if (twoColumns) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xl),
                ) {
                    PlayerColumn(
                        modifier = Modifier.weight(1f).fillMaxSize(),
                        artSize = wideArt,
                        playback = playback,
                        likedIds = likedIds,
                        onTogglePlayPause = onTogglePlayPause,
                        onPrevious = onPrevious,
                        onNext = onNext,
                        onSeek = onSeek,
                        onShuffle = onShuffle,
                        onRepeat = onRepeat,
                        onSpeed = onSpeed,
                        onToggleLike = onToggleLike,
                    )
                    InfoColumn(
                        modifier = Modifier.weight(1f).fillMaxSize(),
                        nowPlaying = nowPlaying,
                        positionMs = nowPlaying.positionMs,
                        lyrics = lyrics,
                        onSeek = onSeek,
                        onSeekToQueueItem = onSeekToQueueItem,
                        onRemoveFromQueue = onRemoveFromQueue,
                        onRetryLyrics = onRetryLyrics,
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    PlayerColumn(
                        modifier = Modifier.weight(1.7f).fillMaxWidth(),
                        artSize = phoneArt,
                        playback = playback,
                        likedIds = likedIds,
                        onTogglePlayPause = onTogglePlayPause,
                        onPrevious = onPrevious,
                        onNext = onNext,
                        onSeek = onSeek,
                        onShuffle = onShuffle,
                        onRepeat = onRepeat,
                        onSpeed = onSpeed,
                        onToggleLike = onToggleLike,
                    )
                    Spacer(Modifier.height(spacing.m))
                    InfoColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        nowPlaying = nowPlaying,
                        positionMs = nowPlaying.positionMs,
                        lyrics = lyrics,
                        onSeek = onSeek,
                        onSeekToQueueItem = onSeekToQueueItem,
                        onRemoveFromQueue = onRemoveFromQueue,
                        onRetryLyrics = onRetryLyrics,
                    )
                }
            }
        }
    }
}

@Composable
private fun TopBar(onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onClose) {
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Close Now Playing")
        }
        Text(
            "Now playing",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
        )
        // Balances the close button so the title stays centred.
        Spacer(Modifier.width(48.dp))
    }
}

@Composable
private fun ErrorBanner(message: String, onDismiss: () -> Unit) {
    val spacing = LocalLunaSpacing.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = spacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(message, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        TextButton(onClick = onDismiss) { Text("Dismiss") }
    }
}

/** Artwork, title, like, seek bar, transport, and the shuffle, repeat and speed row. */
@Composable
private fun PlayerColumn(
    modifier: Modifier,
    artSize: Dp,
    playback: PlaybackUiState,
    likedIds: Set<String>,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
    onShuffle: (Boolean) -> Unit,
    onRepeat: () -> Unit,
    onSpeed: (Float) -> Unit,
    onToggleLike: (Song, Boolean) -> Unit,
) {
    val spacing = LocalLunaSpacing.current
    val nowPlaying = playback.nowPlaying
    val song = nowPlaying.song ?: return
    val liked = song.id in likedIds
    // Scrolls when the stack is taller than its share of the screen (small phones, landscape).
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.s),
    ) {
        LunaArtwork(
            model = song.artworkUri,
            contentDescription = "Artwork for ${song.title}",
            size = artSize,
            radius = LunaRadius.Lg,
            fallbackIcon = Icons.Filled.MusicNote,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    song.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    listOfNotNull(song.displayArtist(), song.album).joinToString(" · "),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = { onToggleLike(song, !liked) }) {
                Icon(
                    imageVector = if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (liked) "Remove from liked" else "Add to liked",
                    tint = if (liked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        SeekBar(
            positionMs = nowPlaying.positionMs,
            durationMs = nowPlaying.durationMs,
            onSeek = onSeek,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onPrevious, enabled = nowPlaying.previous != null) {
                Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous")
            }
            FilledIconButton(onClick = onTogglePlayPause, modifier = Modifier.size(72.dp)) {
                Icon(
                    imageVector = if (nowPlaying.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (nowPlaying.isPlaying) "Pause" else "Play",
                    modifier = Modifier.size(36.dp),
                )
            }
            IconButton(onClick = onNext, enabled = nowPlaying.next != null) {
                Icon(Icons.Filled.SkipNext, contentDescription = "Next")
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = { onShuffle(!nowPlaying.shuffle) },
                modifier = Modifier.semantics {
                    stateDescription = if (nowPlaying.shuffle) "On" else "Off"
                },
            ) {
                Icon(
                    Icons.Filled.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (nowPlaying.shuffle) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onRepeat,
                modifier = Modifier.semantics {
                    stateDescription = when (nowPlaying.repeatMode) {
                        RepeatMode.OFF -> "Off"
                        RepeatMode.ALL -> "Repeat all"
                        RepeatMode.ONE -> "Repeat one"
                    }
                },
            ) {
                Icon(
                    imageVector = if (nowPlaying.repeatMode == RepeatMode.ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                    contentDescription = "Repeat",
                    tint = if (nowPlaying.repeatMode == RepeatMode.OFF) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                )
            }
        }
        SpeedRow(speed = playback.speed, onSpeed = onSpeed)
    }
}

@Composable
private fun SeekBar(positionMs: Long, durationMs: Long, onSeek: (Long) -> Unit) {
    // While the finger is down the slider shows the drag position; the seek happens when it is released.
    var dragMs by remember { mutableStateOf<Float?>(null) }
    val max = if (durationMs > 0) durationMs.toFloat() else 1f
    val shown = (dragMs ?: positionMs.toFloat()).coerceIn(0f, max)
    Column(modifier = Modifier.fillMaxWidth()) {
        Slider(
            value = shown,
            onValueChange = { dragMs = it },
            onValueChangeFinished = {
                dragMs?.let { onSeek(it.toLong()) }
                dragMs = null
            },
            valueRange = 0f..max,
            enabled = durationMs > 0,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Seek position" },
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(NowPlayingPolicy.formatTime(shown.toLong()), style = MaterialTheme.typography.labelMedium)
            Text(NowPlayingPolicy.formatTime(durationMs), style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun SpeedRow(speed: Float, onSpeed: (Float) -> Unit) {
    val spacing = LocalLunaSpacing.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.xs, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NowPlayingPolicy.SpeedSteps.forEach { step ->
            FilterChip(
                selected = step == speed,
                onClick = { onSpeed(step) },
                label = { Text(NowPlayingPolicy.speedLabel(step)) },
                modifier = Modifier.semantics { contentDescription = "Speed ${NowPlayingPolicy.speedLabel(step)}" },
            )
        }
    }
}

/** Lyrics and queue, as tabs. */
@Composable
private fun InfoColumn(
    modifier: Modifier,
    nowPlaying: NowPlaying,
    positionMs: Long,
    lyrics: LyricsUiState,
    onSeek: (Long) -> Unit,
    onSeekToQueueItem: (Int) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onRetryLyrics: () -> Unit,
) {
    var tab by remember { mutableIntStateOf(0) }
    Column(modifier = modifier) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Lyrics") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Queue") })
        }
        when (tab) {
            0 -> LyricsPanel(lyrics, positionMs, onSeek, onRetryLyrics)
            else -> QueuePanel(nowPlaying, onSeekToQueueItem, onRemoveFromQueue)
        }
    }
}

@Composable
private fun LyricsPanel(
    lyrics: LyricsUiState,
    positionMs: Long,
    onSeek: (Long) -> Unit,
    onRetryLyrics: () -> Unit,
) {
    val spacing = LocalLunaSpacing.current
    val reduceMotion = LocalReduceMotion.current
    when (lyrics) {
        LyricsUiState.Idle, LyricsUiState.Loading -> Box(Modifier.fillMaxSize().padding(spacing.xl), Alignment.Center) {
            CircularProgressIndicator()
        }
        LyricsUiState.NotFound -> LunaEmptyState(
            icon = Icons.Filled.MusicNote,
            title = "No lyrics",
            message = "No lyrics are stored on this device for this song.",
            modifier = Modifier.fillMaxSize(),
        )
        is LyricsUiState.Failed -> Column(
            modifier = Modifier.fillMaxSize().padding(spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(lyrics.message, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(spacing.m))
            Button(onClick = onRetryLyrics) { Text("Try again") }
        }
        is LyricsUiState.Ready -> {
            val track = lyrics.track
            if (track.lines.isEmpty()) {
                LunaEmptyState(
                    icon = Icons.Filled.MusicNote,
                    title = "No lyrics",
                    message = "The stored lyrics for this song are empty.",
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (track.isSynced) {
                val current = track.lineIndexAt(positionMs)
                val listState = rememberLazyListState()
                LaunchedEffect(current) {
                    if (current >= 0) {
                        if (reduceMotion) listState.scrollToItem(current) else listState.animateScrollToItem(current)
                    }
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = spacing.xl),
                ) {
                    itemsIndexed(track.lines) { index, line ->
                        val isCurrent = index == current
                        Text(
                            text = line.text,
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                            color = if (isCurrent) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = spacing.s)
                                .clickable(enabled = line.timeMs >= 0) { onSeek(line.timeMs + track.offsetMs) },
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = spacing.xl),
                ) {
                    Text(
                        track.lines.joinToString("\n") { it.text },
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun QueuePanel(
    nowPlaying: NowPlaying,
    onSeekToQueueItem: (Int) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
) {
    val spacing = LocalLunaSpacing.current
    val queue = nowPlaying.queue
    if (queue.isEmpty()) {
        LunaEmptyState(
            icon = Icons.Filled.MusicNote,
            title = "Queue is empty",
            message = "Play a song from your library to fill the queue.",
            modifier = Modifier.fillMaxSize(),
        )
        return
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = spacing.s)) {
        itemsIndexed(queue) { index, item ->
            val current = index == nowPlaying.queueIndex
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSeekToQueueItem(index) }
                    .padding(horizontal = spacing.xs, vertical = spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(horizontal = spacing.s)) {
                    Text(
                        item.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        item.displayArtist(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = { onRemoveFromQueue(index) }) {
                    Icon(Icons.Filled.Close, contentDescription = "Remove ${item.title} from queue")
                }
            }
        }
    }
}
