package com.luna.app.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.core.view.WindowCompat
import com.luna.core.designsystem.components.ThemeModeOption
import com.luna.core.designsystem.components.ThemeModeSample
import com.luna.core.designsystem.theme.LocalLunaSpacing
import com.luna.core.domain.model.ThemeMode

/** One theme choice on the Appearance list: the stored mode, its label and a one-line description. */
data class AppearanceChoice(val mode: ThemeMode, val title: String, val description: String)

/**
 * The Appearance choices offered in V1, in display order. Light, System and dynamic colour are not
 * offered (D-V1, freeze §4.6). Artwork is the artwork-derived theme; with no artwork it shows Macha dark.
 */
val AppearanceChoices: List<AppearanceChoice> = listOf(
    AppearanceChoice(
        mode = ThemeMode.MACHA_DARK,
        title = "Macha dark",
        description = "The default dark theme",
    ),
    AppearanceChoice(
        mode = ThemeMode.AMOLED_BLACK,
        title = "AMOLED black",
        description = "True black background for OLED screens",
    ),
    AppearanceChoice(
        mode = ThemeMode.ARTWORK,
        title = "Artwork",
        description = "Colours from the current track. Macha dark when no artwork is playing.",
    ),
)

/**
 * Settings root. Only Appearance is offered in this milestone: other sections are not shown until
 * their controls are implemented, so no control here is a placeholder.
 *
 * [mode] is the saved theme. Choosing a row calls [onSelectMode]; the app applies it at once and
 * saves it, so the selection is reflected by the saved value rather than a local copy.
 */
@Composable
fun SettingsScreen(
    mode: ThemeMode,
    onSelectMode: (ThemeMode) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalLunaSpacing.current
    LightStatusBarIcons()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.s, vertical = spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        Column(modifier = Modifier.padding(horizontal = spacing.l, vertical = spacing.s)) {
            Text(
                text = "Appearance",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.semantics { heading() },
            )
        }

        // The preview shows the chosen theme. It uses no track artwork, so ARTWORK shows the Macha fallback here.
        ThemeModeSample(
            mode = mode,
            modifier = Modifier.padding(horizontal = spacing.l, vertical = spacing.s),
        )

        Column(modifier = Modifier.selectableGroup()) {
            AppearanceChoices.forEach { choice ->
                ThemeModeOption(
                    title = choice.title,
                    description = choice.description,
                    selected = choice.mode == mode,
                    onSelect = { onSelectMode(choice.mode) },
                )
            }
        }
    }
}

/**
 * Every Macha theme is dark (the app always resolves a dark scheme), so the status-bar clock and
 * icons must be light. Without this they are drawn dark on the dark Settings background. The
 * previous setting is restored when Settings leaves composition.
 */
@Composable
private fun LightStatusBarIcons() {
    val window = LocalContext.current.findActivityWindow() ?: return
    val view = LocalView.current
    DisposableEffect(window) {
        val controller = WindowCompat.getInsetsController(window, view)
        val previous = controller.isAppearanceLightStatusBars
        controller.isAppearanceLightStatusBars = false
        onDispose { controller.isAppearanceLightStatusBars = previous }
    }
}

private tailrec fun Context.findActivityWindow(): android.view.Window? = when (this) {
    is Activity -> window
    is ContextWrapper -> baseContext.findActivityWindow()
    else -> null
}
