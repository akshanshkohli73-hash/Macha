package com.luna.core.designsystem.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.luna.core.designsystem.components.ArtworkSwatches
import com.luna.core.domain.model.ThemeMode
import com.luna.core.domain.model.ThemeModeCodec

/** Whether the user has disabled system animations; all Luna motion must honour this. */
val LocalReduceMotion = staticCompositionLocalOf { false }

/**
 * Theme inputs. The app shell reads the saved [themeMode] from `ThemeSettingsStore`.
 *
 * [darkTheme] is a preview and test override only. The app never sets it, so the app always uses a
 * dark theme. Light is not offered in V1 (D-V1, freeze §4.6). Android system dynamic colour is not
 * a field here, and it cannot be selected.
 */
data class LunaThemeConfig(
    val themeMode: ThemeMode = ThemeModeCodec.DEFAULT,
    val darkTheme: Boolean? = null,
    val density: UiDensity = UiDensity.COMFORTABLE,
)

/**
 * Applies Macha's theme. [artwork] is used only in ARTWORK mode. Null, or an unreadable palette,
 * falls back to the Macha dark palette.
 */
@Composable
fun LunaTheme(
    config: LunaThemeConfig = LunaThemeConfig(),
    artwork: ArtworkSwatches? = null,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = ThemePolicy.resolve(
        mode = config.themeMode,
        artwork = artwork,
        dark = config.darkTheme ?: true,
    )

    CompositionLocalProvider(
        LocalReduceMotion provides context.reduceMotionEnabled(),
        LocalLunaSpacing provides LunaSpacing().scaled(config.density.scale),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LunaTypography,
            shapes = LunaShapes,
            content = content,
        )
    }
}

/** True when the system has animations turned off (e.g. "Remove animations" accessibility). */
fun Context.reduceMotionEnabled(): Boolean =
    Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f

private fun LunaSpacing.scaled(scale: Float) = LunaSpacing(
    xs = xs * scale, s = s * scale, m = m * scale, l = l * scale,
    xl = xl * scale, xxl = xxl * scale, xxxl = xxxl * scale,
)
