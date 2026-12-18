package com.vision.tv.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Sistema visual inspirado en Magis TV / plataformas OTT modernas
 */
object VisionColors {
    val Background = Color(0xFF070A12)
    val Sidebar = Color(0xFF0B101B)
    val Surface = Color(0xFF0E1420)
    val SurfaceElevated = Color(0xFF151E2E)
    val SurfaceCard = Color(0xFF182235)
    val SurfaceCardFocused = Color(0xFF23334F)

    val Primary = Color(0xFF1E90FF)
    val PrimaryGlow = Color(0xFF00D4FF)
    val Secondary = Color(0xFFFF8A00)
    val Accent = Color(0xFF00E5A3)
    val LiveRed = Color(0xFFFF334B)
    val Gold = Color(0xFFFFC107)
    val Error = Color(0xFFFF5555)

    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFAAB4C8)
    val TextTertiary = Color(0xFF6B778F)

    val Border = Color(0xFF26334D)
    val BorderFocused = PrimaryGlow
}

@Composable
fun VisionTVTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = VisionColors.Primary,
            onPrimary = Color.White,
            secondary = VisionColors.Secondary,
            onSecondary = Color.Black,
            background = VisionColors.Background,
            onBackground = VisionColors.TextPrimary,
            surface = VisionColors.Surface,
            onSurface = VisionColors.TextPrimary,
            surfaceVariant = VisionColors.SurfaceCard,
            onSurfaceVariant = VisionColors.TextSecondary,
            error = VisionColors.Error,
            onError = Color.White
        ),
        content = content
    )
}
