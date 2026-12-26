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

enum class AspectRatioMode(val label: String) {
    FIT("Fit"),
    FILL("Fill"),
    STRETCH("Stretch"),
    RATIO_16_9("16:9")
}

enum class SortOption(val label: String) {
    DATE_DESC("Newest"),
    NAME_ASC("Name A–Z"),
    DURATION_DESC("Longest"),
    SIZE_DESC("Largest")
}

data class SubtitleStyle(
    val fontSizeSp: Float = 18f,
    val textColorArgb: Long = 0xFFFFFFFF,
    val bgAlpha: Float = 0.45f,
    val bottomPaddingDp: Float = 42f,
    val syncDelayMs: Long = 0L
) {
    val composeColor: Color get() = Color(textColorArgb)
}

fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val totalSeconds = ms / 1000
    val seconds = totalSeconds % 60
    val minutes = (totalSeconds / 60) % 60
    val hours = totalSeconds / 3600
    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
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
