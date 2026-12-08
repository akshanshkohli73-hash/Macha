package com.macha.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Macha violet brand seed (docs §2). Used when dynamic color is unavailable (< Android 12). */
val MachaSeed = Color(0xFF6C5CE7)

// Fallback schemes: hand-tuned around the violet seed. Dark is primary; surfaces avoid pure black
// to prevent OLED smear (docs §11).
val MachaDarkScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFFC9BEFF),
    onPrimary = Color(0xFF2A1A7A),
    primaryContainer = Color(0xFF41329E),
    onPrimaryContainer = Color(0xFFE6DFFF),
    secondary = Color(0xFFCAC3DC),
    onSecondary = Color(0xFF332D41),
    surface = Color(0xFF0E0E12),
    onSurface = Color(0xFFE5E1E9),
    surfaceVariant = Color(0xFF2A2A33),
    onSurfaceVariant = Color(0xFFC9C5D0),
    outline = Color(0xFF938F99),
    error = Color(0xFFFFB4AB),
)

val MachaLightScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF5A48D0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE6DFFF),
    onPrimaryContainer = Color(0xFF1B0A60),
    secondary = Color(0xFF615B71),
    onSecondary = Color(0xFFFFFFFF),
    surface = Color(0xFFFCF8FF),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE6E0EC),
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFF7A757F),
    error = Color(0xFFBA1A1A),
)
