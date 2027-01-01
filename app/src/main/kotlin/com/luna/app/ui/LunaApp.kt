package com.luna.app.ui

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import com.luna.core.designsystem.glass.GlassTierPolicy
import com.luna.core.designsystem.glass.LocalGlassTier
import com.luna.core.designsystem.glass.LocalHazeState
import com.luna.core.designsystem.theme.LocalReduceMotion
import com.luna.core.domain.model.ThemeModeCodec
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze

/** The bottom navigation destinations (D-N2: separate destinations, approved). */
enum class LunaTab(val label: String) {
    Library("Library"),
    Liked("Liked"),
    Playlists("Playlists"),
}

/**
 * Root shell: bottom navigation with three destinations, and a floating glass mini player above the bar.
 * The content area ends at the top of the navigation bar, and the mini player's clearance is measured from that
 * edge, so a list's last row (or a footer) is never covered. Nothing here is a placeholder.
 */
@Composable
fun LunaApp(
    viewModel: LibraryViewModel = hiltViewModel(),
    collections: CollectionsViewModel = hiltViewModel(),
    theme: ThemeViewModel = hiltViewModel(),
) {
    val playback by viewModel.playbackState.collectAsState()
    // The saved theme; null until loaded (MainActivity holds the splash until then), so Settings shows the default.
    val savedMode by theme.mode.collectAsState()
    // A theme change must repaint the whole window, including an open Now Playing layer. On device evidence, with
    // Now Playing open, the new colour was composed but the frame kept the old one until the window was invalidated.
    val rootView = LocalView.current.rootView
    LaunchedEffect(savedMode) { rootView.invalidate() }
    val hazeState = remember { HazeState() }
    // Chosen once per run: the API level does not change while the app is open.
    val tier = remember {
        GlassTierPolicy.tierFor(Build.VERSION.SDK_INT, reduceTransparency = false)
    }
    var tabIndex by rememberSaveable { mutableStateOf(0) }
    var openPlaylistId by rememberSaveable { mutableStateOf<String?>(null) }
    val tab = LunaTab.values()[tabIndex]

    // Back leaves a playlist first; from a tab it goes back out of the app as usual.
    BackHandler(enabled = tab == LunaTab.Playlists && openPlaylistId != null) { openPlaylistId = null }
    // Settings is a full-screen layer opened from the Library header. Back closes it.
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = settingsOpen) { settingsOpen = false }
    // Now Playing is a full-screen layer above the shell. Back closes it first (registered last, so it wins).
    var nowPlayingOpen by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = nowPlayingOpen) { nowPlayingOpen = false }

    val density = LocalDensity.current
    var contentBottomPx by remember { mutableFloatStateOf(0f) }
    var miniTopPx by remember { mutableFloatStateOf(0f) }
    var navHeightPx by remember { mutableFloatStateOf(0f) }
    val navHeight: Dp = with(density) { navHeightPx.toDp() }
    val miniClearance = if (playback.nowPlaying.song != null) {
        with(density) { (contentBottomPx - miniTopPx).coerceAtLeast(0f).toDp() }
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
            Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                // The content box ends where the navigation bar begins; the spacer below reserves that space.
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .onGloballyPositioned { contentBottomPx = it.positionInRoot().y + it.size.height }
                        .haze(hazeState),
                ) {
                    when (tab) {
                        LunaTab.Library -> LibraryScreen(
                            bottomInset = miniClearance,
                            onOpenSettings = { settingsOpen = true },
                        )
                        LunaTab.Liked -> LikedTab(collections, playback.nowPlaying.song?.id, miniClearance)
                        LunaTab.Playlists -> {
                            val id = openPlaylistId
                            if (id == null) {
                                PlaylistsTab(collections, miniClearance, onOpen = { openPlaylistId = it })
                            } else {
                                PlaylistDetailTab(
                                    id = id,
                                    collections = collections,
                                    currentSongId = playback.nowPlaying.song?.id,
                                    bottomInset = miniClearance,
                                    onBack = { openPlaylistId = null },
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(navHeight))
            }

            // Hidden while Now Playing is open: the full-screen layer replaces it, so the two never compete for input.
            if (!nowPlayingOpen) MiniPlayer(
                nowPlaying = playback.nowPlaying,
                onTogglePlayPause = viewModel::togglePlayPause,
                onPrevious = viewModel::previous,
                onNext = viewModel::next,
                onOpen = { nowPlayingOpen = true },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 12.dp, end = 12.dp, bottom = navHeight + 8.dp)
                    .onGloballyPositioned { miniTopPx = it.positionInRoot().y },
            )

            NavigationBar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .onGloballyPositioned { navHeightPx = it.size.height.toFloat() },
            ) {
                LunaTab.values().forEachIndexed { index, destination ->
                    NavigationBarItem(
                        selected = index == tabIndex,
                        onClick = {
                            tabIndex = index
                            if (destination != LunaTab.Playlists) openPlaylistId = null
                        },
                        icon = {
                            Icon(
                                imageVector = when (destination) {
                                    LunaTab.Library -> Icons.Filled.LibraryMusic
                                    LunaTab.Liked -> Icons.Filled.Favorite
                                    LunaTab.Playlists -> Icons.AutoMirrored.Filled.QueueMusic
                                },
                                contentDescription = null,
                            )
                        },
                        label = { androidx.compose.material3.Text(destination.label) },
                    )
                }
            }

            // Settings: a restrained fade, and no motion when the system asks for reduced motion.
            val reduceMotion = LocalReduceMotion.current
            AnimatedVisibility(
                visible = settingsOpen,
                modifier = Modifier.fillMaxSize(),
                enter = if (reduceMotion) EnterTransition.None else fadeIn(animationSpec = tween(150)),
                exit = if (reduceMotion) ExitTransition.None else fadeOut(animationSpec = tween(120)),
            ) {
                SettingsScreen(
                    mode = savedMode ?: ThemeModeCodec.DEFAULT,
                    onSelectMode = theme::setMode,
                    onBack = { settingsOpen = false },
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                )
            }

            if (nowPlayingOpen) {
                NowPlayingRoute(onClose = { nowPlayingOpen = false })
            }
        }
    }
}

@Composable
private fun LikedTab(collections: CollectionsViewModel, currentSongId: String?, bottomInset: Dp) {
    val songs by collections.likedSongs.collectAsState()
    val error by collections.error.collectAsState()
    var actionSong by remember { mutableStateOf<com.luna.core.domain.model.Song?>(null) }
    LikedScreen(
        songs = songs,
        error = error,
        currentSongId = currentSongId,
        bottomInset = bottomInset,
        onPlay = collections::playSongs,
        onToggleLike = { song, liked -> collections.setLiked(song, liked) },
        onMore = { actionSong = it },
        onDismissError = collections::dismissError,
    )
    actionSong?.let { SongActionsHost(song = it, collections = collections, onDismiss = { actionSong = null }) }
}

@Composable
private fun PlaylistsTab(collections: CollectionsViewModel, bottomInset: Dp, onOpen: (String) -> Unit) {
    val playlists by collections.playlists.collectAsState()
    val error by collections.error.collectAsState()
    var creating by remember { mutableStateOf(false) }
    PlaylistsScreen(
        playlists = playlists,
        error = error,
        bottomInset = bottomInset,
        onOpen = onOpen,
        onCreate = { creating = true },
        onDismissError = collections::dismissError,
    )
    if (creating) {
        PlaylistNameDialog(
            title = "New playlist",
            initialName = "",
            confirmLabel = "Create",
            onConfirm = { name ->
                collections.createPlaylist(name)
                creating = false
            },
            onDismiss = { creating = false },
        )
    }
}

@Composable
private fun PlaylistDetailTab(
    id: String,
    collections: CollectionsViewModel,
    currentSongId: String?,
    bottomInset: Dp,
    onBack: () -> Unit,
) {
    val state by remember(id) { collections.observePlaylist(id) }
        .collectAsState(initial = PlaylistState.Loading)
    val error by collections.error.collectAsState()
    var renaming by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    PlaylistDetailScreen(
        state = state,
        error = error,
        currentSongId = currentSongId,
        bottomInset = bottomInset,
        onBack = onBack,
        onPlay = collections::playSongs,
        onRename = { renaming = true },
        onDelete = { confirmDelete = true },
        onMove = { from, to -> collections.movePlaylistSong(id, from, to) },
        onRemove = { song -> collections.removeFromPlaylist(id, song.id) },
        onDismissError = collections::dismissError,
    )
    val ready = state as? PlaylistState.Ready
    if (renaming && ready != null) {
        PlaylistNameDialog(
            title = "Rename playlist",
            initialName = ready.playlist.name,
            confirmLabel = "Save",
            onConfirm = { name ->
                collections.renamePlaylist(id, name)
                renaming = false
            },
            onDismiss = { renaming = false },
        )
    }
    if (confirmDelete && ready != null) {
        ConfirmDialog(
            title = "Delete \"${ready.playlist.name}\"?",
            message = "The playlist is removed. Its songs stay in your library.",
            confirmLabel = "Delete",
            onConfirm = {
                confirmDelete = false
                collections.deletePlaylist(id)
                onBack()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

/** Opens the song's menu for any screen. Like state and playlist membership come from the live flows. */
@Composable
fun SongActionsHost(
    song: com.luna.core.domain.model.Song,
    collections: CollectionsViewModel,
    onDismiss: () -> Unit,
) {
    val liked by collections.likedSongs.collectAsState()
    val playlists by collections.playlists.collectAsState()
    var creating by remember { mutableStateOf(false) }
    val isLiked = liked?.any { it.id == song.id } ?: song.liked
    SongActionsSheet(
        song = song,
        liked = isLiked,
        playlists = playlists,
        onToggleLike = { collections.setLiked(song, !isLiked) },
        onToggleMembership = { playlist, member -> collections.setMembership(playlist.id, song.id, member) },
        onNewPlaylist = { creating = true },
        onDismiss = onDismiss,
    )
    if (creating) {
        PlaylistNameDialog(
            title = "New playlist",
            initialName = "",
            confirmLabel = "Create and add",
            onConfirm = { name ->
                collections.createPlaylist(name) { id -> collections.setMembership(id, song.id, inPlaylist = false) }
                creating = false
                onDismiss()
            },
            onDismiss = { creating = false },
        )
    }
}
