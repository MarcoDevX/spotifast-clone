package com.spotifast.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    background = DarkBackground,
    surface = SurfaceColor,
    primary = AccentColor,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun SpotifastTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, typography = SpotifastTypography, content = content)
}
