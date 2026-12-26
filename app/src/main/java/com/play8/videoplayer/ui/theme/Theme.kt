package com.play8.videoplayer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Play8Black = Color(0xFF000000)
val Play8Surface = Color(0xFF121214)
val Play8SurfaceElevated = Color(0xFF1A1D1B)
val Play8GlassDark = Color(0xD6141816)
val Play8GlassPill = Color(0xE0131815)
val Play8Hairline = Color(0x22FFFFFF)
val Play8Green = Color(0xFF22C55E)
val Play8GreenBright = Color(0xFF00E676)
val Play8GreenDeep = Color(0xFF0A2E1A)
val Play8GreenGlow = Color(0x3322C55E)
val Play8TextPrimary = Color(0xFFFFFFFF)
val Play8TextSecondary = Color(0xFF9CA3AF)
val Play8TextMuted = Color(0xFF6B7280)
val Play8Danger = Color(0xFFFF4D4D)

private val Play8DarkScheme = darkColorScheme(
    primary = Play8Green,
    secondary = Play8GreenBright,
    background = Play8Black,
    surface = Play8Surface,
    surfaceVariant = Play8SurfaceElevated,
    onPrimary = Color(0xFF021409),
    onSecondary = Color(0xFF021409),
    onBackground = Play8TextPrimary,
    onSurface = Play8TextPrimary,
    onSurfaceVariant = Play8TextSecondary
)

private val Play8Typography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        letterSpacing = (-0.6).sp,
        color = Play8TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        letterSpacing = (-0.3).sp,
        color = Play8TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = Play8TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        color = Play8TextSecondary
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        letterSpacing = 0.2.sp,
        color = Play8TextPrimary
    )
)

@Composable
fun Play8Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Play8DarkScheme,
        typography = Play8Typography,
        content = content
    )
}
