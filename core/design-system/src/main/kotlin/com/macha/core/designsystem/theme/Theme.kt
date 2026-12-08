package com.macha.core.designsystem.theme

import android.content.Context
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/** Whether the user has disabled system animations; all Macha motion must honour this. */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** User-selectable theme preferences (persisted in DataStore by the app layer). */
data class MachaThemeConfig(
    val darkTheme: Boolean? = null,        // null = follow system
    val useDynamicColor: Boolean = true,   // Android 12+ only
    val density: UiDensity = UiDensity.COMFORTABLE,
)

@Composable
fun MachaTheme(
    config: MachaThemeConfig = MachaThemeConfig(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val dark = config.darkTheme ?: isSystemInDarkTheme()
    val colorScheme = when {
        config.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> MachaDarkScheme
        else -> MachaLightScheme
    }

    CompositionLocalProvider(
        LocalReduceMotion provides context.reduceMotionEnabled(),
        LocalMachaSpacing provides MachaSpacing().scaled(config.density.scale),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MachaTypography,
            shapes = MachaShapes,
            content = content,
        )
    }
}

/** True when the system has animations turned off (e.g. "Remove animations" accessibility). */
fun Context.reduceMotionEnabled(): Boolean =
    Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f

private fun MachaSpacing.scaled(scale: Float) = MachaSpacing(
    xs = xs * scale, s = s * scale, m = m * scale, l = l * scale,
    xl = xl * scale, xxl = xxl * scale, xxxl = xxxl * scale,
)
