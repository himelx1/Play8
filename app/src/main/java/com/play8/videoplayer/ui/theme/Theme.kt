package com.play8.videoplayer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.play8.videoplayer.data.model.DefaultPalettes
import com.play8.videoplayer.data.model.ThemePalette

val LocalPlay8Palette = staticCompositionLocalOf { DefaultPalettes[0] }

val Play8TextPrimary: Color
    @Composable get() = LocalPlay8Palette.current.textPrimary

val Play8TextSecondary: Color
    @Composable get() = LocalPlay8Palette.current.textSecondary

val Play8Danger = Color(0xFFFF4D4D)

private val Play8Type = Typography(
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.ExtraBold, fontSize = 27.sp, letterSpacing = (-0.6).sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 19.sp, letterSpacing = (-0.3).sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 14.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 11.sp)
)

@Composable
fun Play8Theme(palette: ThemePalette, content: @Composable () -> Unit) {
    val scheme = if (palette.isLight) {
        lightColorScheme(
            primary = palette.accent,
            secondary = palette.accent,
            background = palette.bg60,
            surface = palette.surface30,
            onPrimary = palette.onAccent,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary
        )
    } else {
        darkColorScheme(
            primary = palette.accent,
            secondary = palette.accent,
            background = palette.bg60,
            surface = palette.surface30,
            onPrimary = palette.onAccent,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            onSurfaceVariant = palette.textSecondary
        )
    }
    CompositionLocalProvider(LocalPlay8Palette provides palette) {
        MaterialTheme(colorScheme = scheme, typography = Play8Type, content = content)
    }
}
