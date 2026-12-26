package com.play8.videoplayer.data.prefs

import android.content.Context
import com.play8.videoplayer.data.model.DefaultPalettes
import com.play8.videoplayer.data.model.FolderSortOption
import com.play8.videoplayer.data.model.ResumePolicy
import com.play8.videoplayer.data.model.SortDirection
import com.play8.videoplayer.data.model.SortOption
import com.play8.videoplayer.data.model.SubtitleStyle
import com.play8.videoplayer.data.model.ThemePalette
import java.security.MessageDigest

class Play8Preferences(context: Context) {
    private val prefs = context.getSharedPreferences("play8_v5_prefs", Context.MODE_PRIVATE)

    fun hasVaultPin(): Boolean = !prefs.getString(KEY_VAULT_PIN, null).isNullOrEmpty()
    fun setVaultPin(pin: String) { prefs.edit().putString(KEY_VAULT_PIN, sha256(pin)).apply() }
    fun verifyVaultPin(pin: String): Boolean = prefs.getString(KEY_VAULT_PIN, null) == sha256(pin)

    // Independent Video Tab Sort & Grid
    fun getVideoSortOption(): SortOption = SortOption.entries.firstOrNull {
        it.name == prefs.getString(KEY_VIDEO_SORT, SortOption.DEFAULT.name)
    } ?: SortOption.DEFAULT
    fun setVideoSortOption(o: SortOption) { prefs.edit().putString(KEY_VIDEO_SORT, o.name).apply() }

    fun getVideoSortDirection(): SortDirection = SortDirection.entries.firstOrNull {
        it.name == prefs.getString(KEY_VIDEO_SORT_DIR, SortDirection.DESC.name)
    } ?: SortDirection.DESC
    fun setVideoSortDirection(d: SortDirection) { prefs.edit().putString(KEY_VIDEO_SORT_DIR, d.name).apply() }

    fun isVideoGridMode(): Boolean = prefs.getBoolean(KEY_VIDEO_GRID_MODE, false)
    fun setVideoGridMode(grid: Boolean) { prefs.edit().putBoolean(KEY_VIDEO_GRID_MODE, grid).apply() }

    // Independent Folder Tab Sort & Grid
    fun getFolderSortOption(): FolderSortOption = FolderSortOption.entries.firstOrNull {
        it.name == prefs.getString(KEY_FOLDER_SORT, FolderSortOption.DEFAULT.name)
    } ?: FolderSortOption.DEFAULT
    fun setFolderSortOption(o: FolderSortOption) { prefs.edit().putString(KEY_FOLDER_SORT, o.name).apply() }

    fun getFolderSortDirection(): SortDirection = SortDirection.entries.firstOrNull {
        it.name == prefs.getString(KEY_FOLDER_SORT_DIR, SortDirection.DESC.name)
    } ?: SortDirection.DESC
    fun setFolderSortDirection(d: SortDirection) { prefs.edit().putString(KEY_FOLDER_SORT_DIR, d.name).apply() }

    fun isFolderGridMode(): Boolean = prefs.getBoolean(KEY_FOLDER_GRID_MODE, false)
    fun setFolderGridMode(grid: Boolean) { prefs.edit().putBoolean(KEY_FOLDER_GRID_MODE, grid).apply() }

    // Independent Playlist Tab Grid
    fun isPlaylistGridMode(): Boolean = prefs.getBoolean(KEY_PLAYLIST_GRID_MODE, false)
    fun setPlaylistGridMode(grid: Boolean) { prefs.edit().putBoolean(KEY_PLAYLIST_GRID_MODE, grid).apply() }

    // Playback & v5 Features
    fun isBgAudioScreenOff(): Boolean = prefs.getBoolean(KEY_BG_AUDIO, true)
    fun setBgAudioScreenOff(v: Boolean) { prefs.edit().putBoolean(KEY_BG_AUDIO, v).apply() }

    fun getResumePolicy(): ResumePolicy = ResumePolicy.entries.firstOrNull {
        it.name == prefs.getString(KEY_RESUME_POLICY, ResumePolicy.ASK.name)
    } ?: ResumePolicy.ASK
    fun setResumePolicy(p: ResumePolicy) { prefs.edit().putString(KEY_RESUME_POLICY, p.name).apply() }

    fun getDoubleTapSkipSeconds(): Int = prefs.getInt(KEY_DOUBLE_TAP_SKIP, 10).coerceIn(5, 30)
    fun setDoubleTapSkipSeconds(sec: Int) { prefs.edit().putInt(KEY_DOUBLE_TAP_SKIP, sec).apply() }

    fun getCrossfadeMs(): Int = prefs.getInt(KEY_CROSSFADE_MS, 0).coerceIn(0, 8000)
    fun setCrossfadeMs(ms: Int) { prefs.edit().putInt(KEY_CROSSFADE_MS, ms).apply() }

    fun isAutoHideWatched(): Boolean = prefs.getBoolean(KEY_AUTO_HIDE_WATCHED, false)
    fun setAutoHideWatched(v: Boolean) { prefs.edit().putBoolean(KEY_AUTO_HIDE_WATCHED, v).apply() }

    fun isRememberTrackSpeed(): Boolean = prefs.getBoolean(KEY_REMEMBER_TRACK_SPEED, true)
    fun setRememberTrackSpeed(v: Boolean) { prefs.edit().putBoolean(KEY_REMEMBER_TRACK_SPEED, v).apply() }

    fun isVisualizerEnabled(): Boolean = prefs.getBoolean(KEY_VISUALIZER, true)
    fun setVisualizerEnabled(v: Boolean) { prefs.edit().putBoolean(KEY_VISUALIZER, v).apply() }

    fun getSeekSensitivity(): Float = prefs.getFloat(KEY_SEEK_SENS, 1.0f)
    fun setSeekSensitivity(v: Float) { prefs.edit().putFloat(KEY_SEEK_SENS, v).apply() }

    fun getVolSensitivity(): Float = prefs.getFloat(KEY_VOL_SENS, 1.0f)
    fun setVolSensitivity(v: Float) { prefs.edit().putFloat(KEY_VOL_SENS, v).apply() }

    fun getBrightSensitivity(): Float = prefs.getFloat(KEY_BRIGHT_SENS, 1.0f)
    fun setBrightSensitivity(v: Float) { prefs.edit().putFloat(KEY_BRIGHT_SENS, v).apply() }

    fun getThemePalette(): ThemePalette {
        val d = DefaultPalettes[0]
        return ThemePalette(
            name = prefs.getString(KEY_THEME_NAME, d.name) ?: d.name,
            dominant60 = prefs.getLong(KEY_THEME_60, d.dominant60),
            secondary30 = prefs.getLong(KEY_THEME_30, d.secondary30),
            accent10 = prefs.getLong(KEY_THEME_10, d.accent10),
            isLight = prefs.getBoolean(KEY_THEME_LIGHT, d.isLight)
        )
    }
    fun setThemePalette(p: ThemePalette) {
        prefs.edit()
            .putString(KEY_THEME_NAME, p.name)
            .putLong(KEY_THEME_60, p.dominant60)
            .putLong(KEY_THEME_30, p.secondary30)
            .putLong(KEY_THEME_10, p.accent10)
            .putBoolean(KEY_THEME_LIGHT, p.isLight)
            .apply()
    }

    fun getBgImageUri(): String? = prefs.getString(KEY_BG_IMAGE, null)
    fun setBgImageUri(uri: String?) { prefs.edit().putString(KEY_BG_IMAGE, uri).apply() }

    fun getBgDimAlpha(): Float = prefs.getFloat(KEY_BG_DIM, 0.72f)
    fun setBgDimAlpha(a: Float) { prefs.edit().putFloat(KEY_BG_DIM, a).apply() }

    fun getSubtitleStyle(): SubtitleStyle = SubtitleStyle(
        fontSizeSp = prefs.getFloat(KEY_SUB_SIZE, 18f),
        textColorArgb = prefs.getLong(KEY_SUB_COLOR, 0xFFFFFFFF),
        bgAlpha = prefs.getFloat(KEY_SUB_BG_ALPHA, 0.55f),
        bottomPaddingDp = prefs.getFloat(KEY_SUB_PADDING, 44f)
    )
    fun setSubtitleStyle(s: SubtitleStyle) {
        prefs.edit()
            .putFloat(KEY_SUB_SIZE, s.fontSizeSp)
            .putLong(KEY_SUB_COLOR, s.textColorArgb)
            .putFloat(KEY_SUB_BG_ALPHA, s.bgAlpha)
            .putFloat(KEY_SUB_PADDING, s.bottomPaddingDp)
            .apply()
    }

    private fun sha256(s: String): String =
        MessageDigest.getInstance("SHA-256").digest(s.toByteArray()).joinToString("") { "%02x".format(it) }

    companion object {
        private const val KEY_VAULT_PIN = "vault_pin"
        private const val KEY_VIDEO_SORT = "video_sort_opt"
        private const val KEY_VIDEO_SORT_DIR = "video_sort_dir"
        private const val KEY_VIDEO_GRID_MODE = "video_grid_mode"
        private const val KEY_FOLDER_SORT = "folder_sort_opt"
        private const val KEY_FOLDER_SORT_DIR = "folder_sort_dir"
        private const val KEY_FOLDER_GRID_MODE = "folder_grid_mode"
        private const val KEY_PLAYLIST_GRID_MODE = "playlist_grid_mode"
        private const val KEY_BG_AUDIO = "bg_audio"
        private const val KEY_RESUME_POLICY = "resume_policy"
        private const val KEY_DOUBLE_TAP_SKIP = "double_tap_skip"
        private const val KEY_CROSSFADE_MS = "crossfade_ms"
        private const val KEY_AUTO_HIDE_WATCHED = "auto_hide_watched"
        private const val KEY_REMEMBER_TRACK_SPEED = "remember_track_speed"
        private const val KEY_VISUALIZER = "visualizer_enabled"
        private const val KEY_SEEK_SENS = "seek_sens"
        private const val KEY_VOL_SENS = "vol_sens"
        private const val KEY_BRIGHT_SENS = "bright_sens"
        private const val KEY_THEME_NAME = "theme_name"
        private const val KEY_THEME_60 = "theme_60"
        private const val KEY_THEME_30 = "theme_30"
        private const val KEY_THEME_10 = "theme_10"
        private const val KEY_THEME_LIGHT = "theme_is_light"
        private const val KEY_BG_IMAGE = "bg_image_uri"
        private const val KEY_BG_DIM = "bg_dim"
        private const val KEY_SUB_SIZE = "sub_size"
        private const val KEY_SUB_COLOR = "sub_color"
        private const val KEY_SUB_BG_ALPHA = "sub_bg_alpha"
        private const val KEY_SUB_PADDING = "sub_padding"
    }
}
