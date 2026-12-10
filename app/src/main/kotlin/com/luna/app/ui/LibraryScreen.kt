package com.luna.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.luna.core.designsystem.components.LunaArtwork
import com.luna.core.designsystem.components.LunaEmptyState
import com.luna.core.designsystem.components.LunaSectionHeader
import com.luna.core.designsystem.theme.LocalLunaSpacing

/** The audio permission required for this Android version. */
fun audioPermission(): String =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.READ_MEDIA_AUDIO
    else Manifest.permission.READ_EXTERNAL_STORAGE

@Composable
fun LibraryScreen(
    modifier: Modifier = Modifier,
    /** Space the floating mini player covers at the bottom; the list scrolls above it. */
    bottomInset: Dp = 0.dp,
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val songs by viewModel.songs.collectAsState()
    val playback by viewModel.playbackState.collectAsState()
    val status by viewModel.status.collectAsState()
    val scanning by viewModel.scanning.collectAsState()
    val spacing = LocalLunaSpacing.current

    var hasPermission by remember {
        mutableStateOf(context.checkSelfPermission(audioPermission()) == PackageManager.PERMISSION_GRANTED)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        hasPermission = context.checkSelfPermission(audioPermission()) == PackageManager.PERMISSION_GRANTED
        // Only an answer about audio access starts a scan; a notification-only answer does not.
        if (results[audioPermission()] == true) viewModel.scanDevice()
    }

    // Scan automatically only when access is already granted and nothing is indexed yet.
    LaunchedEffect(hasPermission) {
        if (hasPermission && songs.isEmpty()) viewModel.scanDevice()
    }

    // Users who granted audio access before notifications existed (or who installed an update)
    // still need the notification permission for the media notification and lock-screen controls.
    // Asked once per time audio access becomes available; a denial is not asked again in this session.
    LaunchedEffect(hasPermission) {
        val notifications = notificationPermission()
        val needsNotifications = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(notifications) != PackageManager.PERMISSION_GRANTED
        if (hasPermission && needsNotifications) permissionLauncher.launch(arrayOf(notifications))
    }

    Column(modifier = modifier.fillMaxSize()) {
        LunaSectionHeader(title = "Library")

        when {
            !hasPermission -> Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                LunaEmptyState(
                    icon = Icons.Filled.LibraryMusic,
                    title = "Allow access to your music",
                    message = "Luna reads audio files already on this device. Nothing is uploaded.",
                )
                Button(onClick = { permissionLauncher.launch(requiredRuntimePermissions(Build.VERSION.SDK_INT).toTypedArray()) }) {
                    Text("Grant access")
                }
            }

            songs.isEmpty() && scanning -> Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) { CircularProgressIndicator() }

            songs.isEmpty() -> Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                LunaEmptyState(
                    icon = Icons.Filled.MusicNote,
                    title = "No music found",
                    message = "No audio files were found on this device.",
                )
                Button(onClick = viewModel::scanDevice) { Text("Scan again") }
            }

            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = spacing.xl + bottomInset),
            ) {
                itemsIndexed(songs, key = { _, song -> song.id }) { index, song ->
                    val isCurrent = playback.nowPlaying.song?.id == song.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.playFrom(songs, index) }
                            .padding(horizontal = spacing.l, vertical = spacing.s),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LunaArtwork(
                            model = song.artworkUri,
                            contentDescription = null,
                            size = 48.dp,
                            fallbackIcon = Icons.Filled.MusicNote,
                        )
                        Column(modifier = Modifier.padding(start = spacing.m).weight(1f)) {
                            Text(
                                song.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isCurrent) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                            Text(
                                listOfNotNull(song.artist, song.album).joinToString(" · "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        status?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                // The footer sits at the bottom of the column, where the mini player floats, so it gets the same clearance as the list.
                modifier = Modifier.padding(start = spacing.l, top = spacing.l, end = spacing.l, bottom = spacing.l + bottomInset),
            )
        }
    }
}
