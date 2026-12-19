package com.xeronith.notes.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class NotesColors(
    val isDark: Boolean,
    val background: Color,
    val onBackground: Color,
    val subtle: Color,
    val glass: Color,
    val glassStrong: Color,
    val glassBorder: Color,
    val accent: Color,
    val accentSecondary: Color,
    val accentTertiary: Color,
    val sheet: Color,
    val sheetBorder: Color,
    val pillBackground: Color,
    val onPillBackground: Color,
    val danger: Color,
    val scrim: Color,
)

private val LightNotesColors = NotesColors(
    isDark = false,
    background = Cream,
    onBackground = Ink,
    subtle = Ink.copy(alpha = 0.52f),
    glass = Color.White.copy(alpha = 0.62f),
    glassStrong = Color.White.copy(alpha = 0.86f),
    glassBorder = Ink.copy(alpha = 0.07f),
    accent = Ember,
    accentSecondary = Violet,
    accentTertiary = Lagoon,
    sheet = Color(0xFFFFFBF7),
    sheetBorder = Ink.copy(alpha = 0.08f),
    pillBackground = Ink,
    onPillBackground = Color(0xFFFFF7EF),
    danger = Dangerous,
    scrim = Color(0xFF1D1713),
)

private val DarkNotesColors = NotesColors(
    isDark = true,
    background = Night,
    onBackground = Moonlight,
    subtle = Moonlight.copy(alpha = 0.5f),
    glass = Color.White.copy(alpha = 0.06f),
    glassStrong = Color.White.copy(alpha = 0.11f),
    glassBorder = Color.White.copy(alpha = 0.1f),
    accent = EmberDark,
    accentSecondary = VioletDark,
    accentTertiary = LagoonDark,
    sheet = NightSheet,
    sheetBorder = Color.White.copy(alpha = 0.09f),
    pillBackground = Moonlight,
    onPillBackground = Color(0xFF14151A),
    danger = DangerousDark,
    scrim = Color.Black,
)

val LocalNotesColors = staticCompositionLocalOf { LightNotesColors }

private val LightScheme = lightColorScheme(
    primary = Ember,
    onPrimary = Color.White,
    secondary = Violet,
    onSecondary = Color.White,
    tertiary = Lagoon,
    background = Cream,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Color(0xFFEFE8DF),
    onSurfaceVariant = Ink.copy(alpha = 0.7f),
    outline = Ink.copy(alpha = 0.2f),
    error = Dangerous,
)

private val DarkScheme = darkColorScheme(
    primary = EmberDark,
    onPrimary = Color(0xFF2A120A),
    secondary = VioletDark,
    onSecondary = Color(0xFF1B1030),
    tertiary = LagoonDark,
    background = Night,
    onBackground = Moonlight,
    surface = NightSheet,
    onSurface = Moonlight,
    surfaceVariant = Color(0xFF20222B),
    onSurfaceVariant = Moonlight.copy(alpha = 0.7f),
    outline = Moonlight.copy(alpha = 0.22f),
    error = DangerousDark,
)

@Composable
fun NotesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkNotesColors else LightNotesColors
    CompositionLocalProvider(LocalNotesColors provides colors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = AppTypography,
            content = content,
        )
    }
}
