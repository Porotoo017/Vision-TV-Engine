package com.vision.tv.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Design System de Vision TV - Estética Premium AMOLED
 * Inspirado en los mejores reproductores IPTV de Play Store
 */
object VisionColors {
    // Fondos AMOLED (negro puro, ahorro energético y contraste premium)
    val Background = Color(0xFF000000)
    val Surface = Color(0xFF0B0B0F)
    val SurfaceElevated = Color(0xFF16161D)
    val SurfaceCard = Color(0xFF1C1C24)
    val SurfaceCardFocused = Color(0xFF2A2A36)

    // Acentos Premium
    val Primary = Color(0xFF4A9EFF)
    val PrimaryGlow = Color(0xFF6BB6FF)
    val Secondary = Color(0xFFFFB84D)
    val Accent = Color(0xFF10D9A0)
    val LiveRed = Color(0xFFFF3B3B)
    val Error = Color(0xFFFF5555)

    // Textos
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFA8A8B8)
    val TextTertiary = Color(0xFF6B6B7B)

    // Bordes
    val Border = Color(0xFF2A2A35)
    val BorderFocused = Primary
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
