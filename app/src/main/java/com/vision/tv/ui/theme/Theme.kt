package com.vision.tv.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val VisionDarkColors = darkColorScheme(
    primary = Color(0xFF1E88E5),
    onPrimary = Color.White,
    background = Color(0xFF0B0D10),
    surface = Color(0xFF141820),
    surfaceVariant = Color(0xFF1C222D),
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun VisionTVTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VisionDarkColors,
        content = content
    )
}
