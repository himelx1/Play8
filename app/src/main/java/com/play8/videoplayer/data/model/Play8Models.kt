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
    val subtitleUriString: String? = null,
    val albumName: String = "",
    val artistName: String = "",
    val albumArtUri: String? = null
)

data class VideoFolder(
    val name: String,
    val path: String,
    val videos: List<VideoItem>,
    val isPinned: Boolean = false
) {
    val count: Int get() = videos.size
    val totalSizeBytes: Long get() = videos.sumOf { it.sizeBytes }
    val newestDateSec: Long get() = videos.maxOfOrNull { it.dateAddedSec } ?: 0L
}

enum class SortOption(val label: String) {
    DEFAULT("Default"),
    DATE("Date"),
    SIZE("Size"),
    NAME("Name"),
    LENGTH("Length")
}

enum class FolderSortOption(val label: String) {
    DEFAULT("Default"),
    NEWEST_VIDEO("Newest"),
    NAME("Name"),
    COUNT("Items"),
    SIZE("Size")
}

enum class SortDirection(val label: String) {
    DESC("Desc"),
    ASC("Asc")
}

enum class AudioGroupKind(val label: String) {
    ALBUM("Album"),
    FOLDER("Folder"),
    ARTIST("Artist")
}

// Single cycling playback mode icon (NO text clutter!)
enum class PlayMode(val label: String) {
    SERIAL("Serial"),
    SHUFFLE("Shuffle"),
    LOOP_ONE("Loop 1"),
    STOP_AFTER("Stop After")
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

enum class AudioConvertFormat(val label: String, val ext: String) {
    MP3("MP3", "mp3"),
    M4A("M4A", "m4a")
}

enum class EqPreset(val label: String, val bandsDb: List<Int>, val bass: Int, val reverb: Boolean, val speed: Float, val pitch: Float) {
    FLAT("Flat", listOf(0, 0, 0, 0, 0), 0, false, 1.0f, 1.0f),
    LOFI("Lo-Fi", listOf(4, 2, -2, -4, -6), 450, true, 0.90f, 0.92f),
    SLOWED_REVERB("Slowed + Reverb", listOf(3, 1, 0, -1, -2), 400, true, 0.85f, 0.85f),
    NIGHTCORE("Nightcore", listOf(2, 0, 1, 3, 4), 250, false, 1.25f, 1.22f),
    BASS("Bass Boost", listOf(8, 5, 1, 0, 1), 850, false, 1.0f, 1.0f),
    VOCAL("Vocal", listOf(-2, 1, 5, 4, 1), 100, false, 1.0f, 1.0f)
}

val DoubleTapSkipOptions = listOf(5, 10, 15, 30)

data class LyricLine(
    val timestampMs: Long,
    val text: String
)

// 60 / 30 / 10 Color Palette Rule (supports both Dark & Light!)
data class ThemePalette(
    val name: String,
    val dominant60: Long,
    val secondary30: Long,
    val accent10: Long,
    val isLight: Boolean = false
) {
    val bg60: Color get() = Color(dominant60)
    val surface30: Color get() = Color(secondary30)
    val accent: Color get() = Color(accent10)
    val textPrimary: Color get() = if (isLight) Color(0xFF111315) else Color(0xFFFFFFFF)
    val textSecondary: Color get() = if (isLight) Color(0xFF4F5965) else Color(0xFFB0B7C0)
    val borderSubtle: Color get() = if (isLight) Color.Black.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.14f)
    val onAccent: Color
        get() {
            val r = ((accent10 shr 16) and 0xFF) / 255.0
            val g = ((accent10 shr 8) and 0xFF) / 255.0
            val b = (accent10 and 0xFF) / 255.0
            val lum = 0.2126 * r + 0.7152 * g + 0.0722 * b
            return if (lum > 0.48) Color(0xFF0A0A0A) else Color(0xFFFFFFFF)
        }
}

val DefaultPalettes = listOf(
    ThemePalette("Emerald Dark", 0xFF0F1112, 0xFF1C2124, 0xFF00C781, isLight = false),
    ThemePalette("Midnight Blue", 0xFF090D18, 0xFF1B263B, 0xFF3B82F6, isLight = false),
    ThemePalette("Obsidian Gold", 0xFF080808, 0xFF201E19, 0xFFD4AF37, isLight = false),
    ThemePalette("Paper Mint", 0xFFF4F6F5, 0xFFFFFFFF, 0xFF008F5D, isLight = true),
    ThemePalette("Alabaster Indigo", 0xFFF5F6FA, 0xFFFFFFFF, 0xFF3F51B5, isLight = true)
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
    data class AudioPlaylistDetail(val playlistId: Long, val name: String) : AppRoute()
    data class AudioGroupDetail(val kind: AudioGroupKind, val title: String, val key: String) : AppRoute()
    data class CourseDetail(val courseId: Long) : AppRoute()
    data class CourseEditor(val video: VideoItem, val existingCourseId: Long? = null) : AppRoute()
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

fun Long.toHexRgb(): String = String.format("#%06X", this and 0xFFFFFFL)
