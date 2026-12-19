package com.vision.tv.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Sistema visual cinematográfico Velo TV
 * Inspirado en plataformas OTT de alta gama: obsidiana profunda, oro champán y carmesí de emisión.
 */
object VisionColors {
    val Background = Color(0xFF06070B)
    val Sidebar = Color(0xFF0A0C12)
    val Surface = Color(0xFF0E1118)
    val SurfaceElevated = Color(0xFF141822)
    val SurfaceCard = Color(0xFF161A25)
    val SurfaceCardFocused = Color(0xFF212737)
    val Glass = Color(0xB80E1118)

    // Acentos editoriales de cine (sin azul genérico)
    val Primary = Color(0xFFE50914)        // Carmesí de emisión en vivo
    val PrimaryGlow = Color(0xFFF5B942)    // Oro champán cinematográfico
    val Secondary = Color(0xFFF5B942)      // Oro champán para VOD/estrenos
    val Accent = Color(0xFF22C55E)         // Verde señal estable HD
    val LiveRed = Color(0xFFE50914)
    val Gold = Color(0xFFF5B942)
    val Error = Color(0xFFFF4D4F)

    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF9EA6B8)
    val TextTertiary = Color(0xFF636B7E)

    val Border = Color(0xFF232836)
    val BorderSubtle = Color(0xFF1A1E29)
    val BorderFocused = Color(0xFFF5B942)
}

@Composable
fun VisionTVTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = VisionColors.Primary,
            onPrimary = Color.White,
            secondary = VisionColors.Secondary,
            onSecondary = Color(0xFF0A0C12),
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
