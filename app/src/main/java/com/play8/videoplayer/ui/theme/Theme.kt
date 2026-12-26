package com.play8.videoplayer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Play8Background = Color(0xFF060A0F)
val Play8Surface = Color(0xFF0D1520)
val Play8Glass = Color(0x52182838)
val Play8GlassStrong = Color(0xB80E1926)
val Play8GlassBorder = Color(0x33FFFFFF)
val Play8Cyan = Color(0xFF00E5FF)
val Play8Teal = Color(0xFF1DE9B6)
val Play8TextPrimary = Color(0xFFF3F8FC)
val Play8TextSecondary = Color(0xFF9AB0C4)
val Play8Danger = Color(0xFFFF5252)

private val Play8DarkScheme = darkColorScheme(
    primary = Play8Cyan,
    secondary = Play8Teal,
    background = Play8Background,
    surface = Play8Surface,
    onPrimary = Color(0xFF021318),
    onSecondary = Color(0xFF021814),
    onBackground = Play8TextPrimary,
    onSurface = Play8TextPrimary,
    onSurfaceVariant = Play8TextSecondary
)

@Composable
fun Play8Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Play8DarkScheme,
        content = content
    )
}
