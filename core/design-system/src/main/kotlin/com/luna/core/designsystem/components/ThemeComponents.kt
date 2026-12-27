package com.luna.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.luna.core.designsystem.theme.LocalLunaSpacing
import com.luna.core.designsystem.theme.LunaTheme
import com.luna.core.designsystem.theme.LunaThemeConfig
import com.luna.core.domain.model.ThemeMode

/** Minimum touch target for an option row (Material accessibility guidance: at least 48 dp). */
private val OptionMinHeight = 56.dp

/**
 * One choice in a radio-style theme list. Stateless: the caller owns the selection. The whole row is
 * the touch target, and TalkBack reads it as a radio button with its selected state.
 */
@Composable
fun ThemeModeOption(
    title: String,
    description: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalLunaSpacing.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = OptionMinHeight)
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton)
            .padding(horizontal = spacing.l, vertical = spacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // onClick is null: the enclosing row handles input, so the button is not focusable twice.
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(spacing.m))
        Column(verticalArrangement = Arrangement.spacedBy(spacing.xs), modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * A small sample of the theme in use: a surface, a title, a supporting line and an accent. Used to
 * preview a [ThemeMode] before it is chosen. With [ThemeMode.ARTWORK] and no artwork it shows Macha.
 */
@Composable
fun ThemeModeSample(mode: ThemeMode, modifier: Modifier = Modifier) {
    LunaTheme(config = LunaThemeConfig(themeMode = mode)) {
        // The outline keeps the card edge visible when the surface is true black (AMOLED, D2).
        Surface(
            modifier = modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(Modifier.padding(LocalLunaSpacing.current.l)) {
                Text(
                    text = "Now playing",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Accent and supporting text",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Preview(name = "Option: Macha dark, selected", showBackground = true)
@Composable
private fun ThemeModeOptionPreview() {
    LunaTheme {
        ThemeModeOption(
            title = "Macha dark",
            description = "The default dark theme",
            selected = true,
            onSelect = {},
        )
    }
}

@Preview(name = "Sample: Macha dark", showBackground = true)
@Composable
private fun ThemeSampleMachaPreview() = ThemeModeSample(ThemeMode.MACHA_DARK)

@Preview(name = "Sample: AMOLED black", showBackground = true)
@Composable
private fun ThemeSampleAmoledPreview() = ThemeModeSample(ThemeMode.AMOLED_BLACK)

@Preview(name = "Sample: Artwork (no artwork shows Macha)", showBackground = true)
@Composable
private fun ThemeSampleArtworkPreview() = ThemeModeSample(ThemeMode.ARTWORK)
