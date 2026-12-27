package com.luna.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.luna.core.designsystem.components.LunaArtwork
import com.luna.core.designsystem.components.LunaEmptyState
import com.luna.core.designsystem.components.LunaSectionHeader
import com.luna.core.designsystem.theme.LocalLunaSpacing
import com.luna.core.domain.model.Playlist
import com.luna.core.domain.model.PlaylistName
import com.luna.core.domain.model.Song
import com.luna.core.domain.model.displayArtist
import androidx.compose.material3.CircularProgressIndicator as Spinner

/** Test tags for the collection screens (used by the device tests). */
object CollectionTags {
    const val LikedList = "liked-list"
    const val PlaylistList = "playlist-list"
    const val NewPlaylist = "new-playlist"
    const val DetailList = "playlist-detail-list"
    const val SongActions = "song-actions"
    fun likeButton(songId: String) = "like-$songId"
    fun playlistRow(playlistId: String) = "playlist-$playlistId"
    fun membership(playlistId: String) = "membership-$playlistId"
}

/** One song line. The trailing slot holds that screen's actions; the whole row plays the song when tapped. */
@Composable
fun SongRow(
    song: Song,
    isCurrent: Boolean,
    onPlay: () -> Unit,
    trailing: @Composable () -> Unit,
) {
    val spacing = LocalLunaSpacing.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlay)
            .padding(start = spacing.l, end = spacing.s, top = spacing.s, bottom = spacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LunaArtwork(model = song.artworkUri, contentDescription = null, size = 48.dp, fallbackIcon = Icons.Filled.MusicNote)
        Column(modifier = Modifier.padding(start = spacing.m).weight(1f)) {
            Text(
                song.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                listOfNotNull(song.displayArtist(), song.album).joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        trailing()
    }
}

@Composable
fun LikeButton(song: Song, liked: Boolean, onToggle: (Boolean) -> Unit) {
    IconButton(
        onClick = { onToggle(!liked) },
        modifier = Modifier.testTag(CollectionTags.likeButton(song.id)),
    ) {
        Icon(
            imageVector = if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = if (liked) "Unlike ${song.title}" else "Like ${song.title}",
            tint = if (liked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun MoreButton(song: Song, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            Icons.Filled.MoreVert,
            contentDescription = "Actions for ${song.title}",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Error line shown when a write failed. Tapping it dismisses the message. */
@Composable
fun ErrorLine(message: String?, onDismiss: () -> Unit) {
    if (message == null) return
    val spacing = LocalLunaSpacing.current
    Text(
        message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onDismiss)
            .padding(horizontal = spacing.l, vertical = spacing.s),
    )
}

@Composable
private fun Centered(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) { content() }
}

@Composable
fun LikedScreen(
    songs: List<Song>?,
    error: String?,
    currentSongId: String?,
    bottomInset: Dp,
    onPlay: (List<Song>, Int) -> Unit,
    onToggleLike: (Song, Boolean) -> Unit,
    onMore: (Song) -> Unit,
    onDismissError: () -> Unit,
) {
    val spacing = LocalLunaSpacing.current
    Column(modifier = Modifier.fillMaxSize()) {
        LunaSectionHeader(title = "Liked songs")
        when {
            songs == null -> Centered { Spinner() }
            songs.isEmpty() -> Centered {
                LunaEmptyState(
                    icon = Icons.Filled.FavoriteBorder,
                    title = "No liked songs yet",
                    message = "Tap the heart on any song to keep it here.",
                )
            }
            else -> LazyColumn(
                modifier = Modifier.weight(1f).testTag(CollectionTags.LikedList),
                contentPadding = PaddingValues(bottom = spacing.xl + bottomInset),
            ) {
                itemsIndexed(songs, key = { _, s -> s.id }) { index, song ->
                    SongRow(
                        song = song,
                        isCurrent = song.id == currentSongId,
                        onPlay = { onPlay(songs, index) },
                        trailing = {
                            LikeButton(song, liked = true) { onToggleLike(song, it) }
                            MoreButton(song) { onMore(song) }
                        },
                    )
                }
            }
        }
        ErrorLine(error, onDismissError)
    }
}

@Composable
fun PlaylistsScreen(
    playlists: List<Playlist>?,
    error: String?,
    bottomInset: Dp,
    onOpen: (String) -> Unit,
    onCreate: () -> Unit,
    onDismissError: () -> Unit,
) {
    val spacing = LocalLunaSpacing.current
    Column(modifier = Modifier.fillMaxSize()) {
        LunaSectionHeader(
            title = "Playlists",
            action = {
                TextButton(onClick = onCreate, modifier = Modifier.testTag(CollectionTags.NewPlaylist)) {
                    Icon(Icons.Filled.PlaylistAdd, contentDescription = null)
                    Spacer(Modifier.size(spacing.s))
                    Text("New playlist")
                }
            },
        )
        when {
            playlists == null -> Centered { Spinner() }
            playlists.isEmpty() -> Centered {
                LunaEmptyState(
                    icon = Icons.AutoMirrored.Filled.QueueMusic,
                    title = "No playlists yet",
                    message = "Create one, then add songs from any song's menu.",
                )
            }
            else -> LazyColumn(
                modifier = Modifier.weight(1f).testTag(CollectionTags.PlaylistList),
                contentPadding = PaddingValues(bottom = spacing.xl + bottomInset),
            ) {
                itemsIndexed(playlists, key = { _, p -> p.id }) { _, playlist ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpen(playlist.id) }
                            .testTag(CollectionTags.playlistRow(playlist.id))
                            .padding(horizontal = spacing.l, vertical = spacing.m),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                playlist.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                            Text(
                                countLabel(playlist.songIds.size),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
        ErrorLine(error, onDismissError)
    }
}

fun countLabel(n: Int): String = if (n == 1) "1 song" else "$n songs"

@Composable
fun PlaylistDetailScreen(
    state: PlaylistState,
    error: String?,
    currentSongId: String?,
    bottomInset: Dp,
    onBack: () -> Unit,
    onPlay: (List<Song>, Int) -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onMove: (from: Int, to: Int) -> Unit,
    onRemove: (Song) -> Unit,
    onDismissError: () -> Unit,
) {
    val spacing = LocalLunaSpacing.current
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.s, vertical = spacing.s),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to playlists")
            }
            val title = (state as? PlaylistState.Ready)?.playlist?.name ?: "Playlist"
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            if (state is PlaylistState.Ready) {
                IconButton(onClick = onRename) {
                    Icon(Icons.Filled.Edit, contentDescription = "Rename playlist")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete playlist")
                }
            }
        }
        when (state) {
            PlaylistState.Loading -> Centered { Spinner() }
            PlaylistState.Missing -> Centered {
                LunaEmptyState(
                    icon = Icons.AutoMirrored.Filled.QueueMusic,
                    title = "Playlist not found",
                    message = "It may have been deleted.",
                )
            }
            is PlaylistState.Ready -> {
                val songs = state.songs
                if (songs.isEmpty()) {
                    Centered {
                        LunaEmptyState(
                            icon = Icons.AutoMirrored.Filled.QueueMusic,
                            title = "This playlist is empty",
                            message = "Open a song's menu in the Library and choose Add to playlist.",
                        )
                    }
                } else {
                    Row(modifier = Modifier.padding(horizontal = spacing.l, vertical = spacing.s)) {
                        Button(onClick = { onPlay(songs, 0) }) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(Modifier.size(spacing.s))
                            Text("Play")
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f).testTag(CollectionTags.DetailList),
                        contentPadding = PaddingValues(bottom = spacing.xl + bottomInset),
                    ) {
                        itemsIndexed(songs, key = { _, s -> s.id }) { index, song ->
                            SongRow(
                                song = song,
                                isCurrent = song.id == currentSongId,
                                onPlay = { onPlay(songs, index) },
                                trailing = {
                                    IconButton(
                                        onClick = { onMove(index, index - 1) },
                                        enabled = index > 0,
                                    ) {
                                        Icon(Icons.Filled.ArrowUpward, contentDescription = "Move ${song.title} up")
                                    }
                                    IconButton(
                                        onClick = { onMove(index, index + 1) },
                                        enabled = index < songs.lastIndex,
                                    ) {
                                        Icon(Icons.Filled.ArrowDownward, contentDescription = "Move ${song.title} down")
                                    }
                                    IconButton(onClick = { onRemove(song) }) {
                                        Icon(Icons.Filled.RemoveCircleOutline, contentDescription = "Remove ${song.title}")
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
        ErrorLine(error, onDismissError)
    }
}

/** Name entry for create and rename. Confirm stays disabled until the name is not blank. */
@Composable
fun PlaylistNameDialog(
    title: String,
    initialName: String,
    confirmLabel: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by remember { mutableStateOf(initialName) }
    val valid = PlaylistName.normalize(text) != null
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Name") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.testTag("playlist-name-field"),
            )
        },
        confirmButton = {
            TextButton(
                onClick = { PlaylistName.normalize(text)?.let(onConfirm) },
                enabled = valid,
            ) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun ConfirmDialog(title: String, message: String, confirmLabel: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirmLabel) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

/**
 * The song's menu: like or unlike, and add to or remove from each playlist. Membership is read from the playlists
 * flow, so a tick changes as soon as the database confirms the change.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongActionsSheet(
    song: Song,
    liked: Boolean,
    playlists: List<Playlist>?,
    onToggleLike: () -> Unit,
    onToggleMembership: (Playlist, Boolean) -> Unit,
    onNewPlaylist: () -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = LocalLunaSpacing.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.testTag(CollectionTags.SongActions),
    ) {
        Column(modifier = Modifier.padding(horizontal = spacing.l).padding(bottom = spacing.xl)) {
            Text(song.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            Text(song.displayArtist(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(spacing.m))
            OutlinedButton(onClick = onToggleLike, modifier = Modifier.fillMaxWidth()) {
                Icon(if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, contentDescription = null)
                Spacer(Modifier.size(spacing.s))
                Text(if (liked) "Remove from Liked songs" else "Add to Liked songs")
            }
            Spacer(Modifier.height(spacing.m))
            Text("Playlists", style = MaterialTheme.typography.titleSmall)
            when {
                playlists == null -> Spinner(modifier = Modifier.padding(spacing.m))
                else -> {
                    playlists.forEach { playlist ->
                        val member = song.id in playlist.songIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleMembership(playlist, member) }
                                .testTag(CollectionTags.membership(playlist.id))
                                .padding(vertical = spacing.s),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(playlist.name, modifier = Modifier.weight(1f), maxLines = 1)
                            if (member) Icon(Icons.Filled.Check, contentDescription = "In ${playlist.name}")
                        }
                    }
                    TextButton(onClick = onNewPlaylist) { Text("New playlist…") }
                }
            }
        }
    }
}
