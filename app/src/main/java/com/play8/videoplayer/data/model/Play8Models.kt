package com.play8.videoplayer.data.model

import androidx.compose.ui.graphics.Color

data class VideoItem(
    val id: Long,
    val title: String,
    val uriString: String,
    val path: String,
    val folderName: String,
    val folderPath: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val width: Int,
    val height: Int,
    val dateAddedSec: Long,
    val isAudio: Boolean = false,
    val isNetworkStream: Boolean = false,
    val isVaultItem: Boolean = false,
    val subtitleUriString: String? = null
)

data class VideoFolder(
    val name: String,
    val path: String,
    val videos: List<VideoItem>
) {
    val count: Int get() = videos.size
    val totalSizeBytes: Long get() = videos.sumOf { it.sizeBytes }
}

enum class SortOption(val label: String) {
    DATE("Date"),
    SIZE("Size"),
    NAME("Name"),
    LENGTH("Length")
}

enum class SortDirection(val label: String) {
    DESC("New → Old"),
    ASC("Old → New")
}

// Single cycling playback mode inside Player ONLY!
enum class PlayMode(val label: String) {
    SERIAL("Serial"),
    SHUFFLE("Shuffle"),
    LOOP_ONE("Loop 1")
}

enum class AspectRatioMode(val label: String) {
    FIT("Fit"),
    FILL("Fill"),
    STRETCH("Stretch"),
    RATIO_16_9("16:9")
}

enum class ResumePolicy(val label: String) {
    ASK("Ask First"),
    ALWAYS_RESUME("Always Resume"),
    ALWAYS_RESTART("Start Over")
}

// 60 / 30 / 10 Color Palette Rule!
data class ThemePalette(
    val name: String,
    val dominant60: Long,
    val secondary30: Long,
    val accent10: Long
) {
    val bg60: Color get() = Color(dominant60)
    val surface30: Color get() = Color(secondary30)
    val accent: Color get() = Color(accent10)
    val onAccent: Color
        get() {
            val r = ((accent10 shr 16) and 0xFF) / 255.0
            val g = ((accent10 shr 8) and 0xFF) / 255.0
            val b = (accent10 and 0xFF) / 255.0
            val lum = 0.2126 * r + 0.7152 * g + 0.0722 * b
            return if (lum > 0.45) Color(0xFF0A0A0A) else Color(0xFFFFFFFF)
        }
}

val DefaultPalettes = listOf(
    ThemePalette("Emerald Dark", 0xFF101010, 0xFF303030, 0xFF00C781),
    ThemePalette("Midnight Blue", 0xFF090D18, 0xFF1B263B, 0xFF3B82F6),
    ThemePalette("Obsidian Gold", 0xFF080808, 0xFF252525, 0xFFD4AF37)
)

data class SubtitleStyle(
    val fontSizeSp: Float = 18f,
    val textColorArgb: Long = 0xFFFFFFFF,
    val bgAlpha: Float = 0.55f,
    val bottomPaddingDp: Float = 44f
) {
    val composeColor: Color get() = Color(textColorArgb)
}

sealed class AppRoute {
    data object Home : AppRoute()
    data object VideoPlayer : AppRoute()
    data object AudioPlayer : AppRoute()
    data object Settings : AppRoute()
    data object SubtitlesSettings : AppRoute()
    data object ThemeStudio : AppRoute()
    data object Vault : AppRoute()
    data object History : AppRoute()
    data object StreamPage : AppRoute()
    data object AudioConverter : AppRoute()
    data object Equalizer : AppRoute()
    data object About : AppRoute()
    data class FolderDetail(val folderPath: String) : AppRoute()
    data class PlaylistDetail(val playlistId: Long, val name: String) : AppRoute()
    data class CourseDetail(val courseId: Long) : AppRoute()
}

fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val totalSeconds = ms / 1000
    val seconds = totalSeconds % 60
    val minutes = (totalSeconds / 60) % 60
    val hours = totalSeconds / 3600
    return if (hours > 0) String.format("%d:%02d:%02d", hours, minutes, seconds)
    else String.format("%02d:%02d", minutes, seconds)
}

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format("%.2f GB", gb)
        mb >= 1.0 -> String.format("%.1f MB", mb)
        else -> String.format("%.0f KB", kb)
    }
}
