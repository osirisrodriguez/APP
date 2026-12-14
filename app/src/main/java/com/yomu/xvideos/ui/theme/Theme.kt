package com.yomu.xvideos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Accent,
    onPrimary = BackgroundBottom,
    primaryContainer = AccentDark,
    onPrimaryContainer = TextPrimary,
    secondary = AccentBright,
    onSecondary = BackgroundBottom,
    background = BackgroundBottom,
    onBackground = TextPrimary,
    surface = BackgroundTop,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFF13251B),
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    outlineVariant = GlassBorderSoft,
    error = Color(0xFFFF6B8A),
    onError = BackgroundBottom,
)

@Composable
fun XvideosTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = AppTypography,
        content = content,
    )
}
