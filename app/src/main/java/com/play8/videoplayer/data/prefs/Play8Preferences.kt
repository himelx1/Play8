package com.play8.videoplayer.data.prefs

import android.content.Context
import com.play8.videoplayer.data.model.DefaultPalettes
import com.play8.videoplayer.data.model.ResumePolicy
import com.play8.videoplayer.data.model.SortDirection
import com.play8.videoplayer.data.model.SortOption
import com.play8.videoplayer.data.model.SubtitleStyle
import com.play8.videoplayer.data.model.ThemePalette
import java.security.MessageDigest

class Play8Preferences(context: Context) {
    private val prefs = context.getSharedPreferences("play8_v3_prefs", Context.MODE_PRIVATE)

    fun hasVaultPin(): Boolean = !prefs.getString(KEY_VAULT_PIN, null).isNullOrEmpty()
    fun setVaultPin(pin: String) { prefs.edit().putString(KEY_VAULT_PIN, sha256(pin)).apply() }
    fun verifyVaultPin(pin: String): Boolean = prefs.getString(KEY_VAULT_PIN, null) == sha256(pin)

    fun getSortOption(): SortOption = SortOption.entries.firstOrNull {
        it.name == prefs.getString(KEY_SORT, SortOption.DATE.name)
    } ?: SortOption.DATE
    fun setSortOption(o: SortOption) { prefs.edit().putString(KEY_SORT, o.name).apply() }

    fun getSortDirection(): SortDirection = SortDirection.entries.firstOrNull {
        it.name == prefs.getString(KEY_SORT_DIR, SortDirection.DESC.name)
    } ?: SortDirection.DESC
    fun setSortDirection(d: SortDirection) { prefs.edit().putString(KEY_SORT_DIR, d.name).apply() }

    fun isGridMode(): Boolean = prefs.getBoolean(KEY_GRID_MODE, false)
    fun setGridMode(grid: Boolean) { prefs.edit().putBoolean(KEY_GRID_MODE, grid).apply() }

    fun isBgAudioScreenOff(): Boolean = prefs.getBoolean(KEY_BG_AUDIO, true)
    fun setBgAudioScreenOff(v: Boolean) { prefs.edit().putBoolean(KEY_BG_AUDIO, v).apply() }

    fun getResumePolicy(): ResumePolicy = ResumePolicy.entries.firstOrNull {
        it.name == prefs.getString(KEY_RESUME_POLICY, ResumePolicy.ASK.name)
    } ?: ResumePolicy.ASK
    fun setResumePolicy(p: ResumePolicy) { prefs.edit().putString(KEY_RESUME_POLICY, p.name).apply() }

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
            accent10 = prefs.getLong(KEY_THEME_10, d.accent10)
        )
    }
    fun setThemePalette(p: ThemePalette) {
        prefs.edit()
            .putString(KEY_THEME_NAME, p.name)
            .putLong(KEY_THEME_60, p.dominant60)
            .putLong(KEY_THEME_30, p.secondary30)
            .putLong(KEY_THEME_10, p.accent10)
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
        private const val KEY_SORT = "sort_opt"
        private const val KEY_SORT_DIR = "sort_dir"
        private const val KEY_GRID_MODE = "grid_mode"
        private const val KEY_BG_AUDIO = "bg_audio"
        private const val KEY_RESUME_POLICY = "resume_policy"
        private const val KEY_SEEK_SENS = "seek_sens"
        private const val KEY_VOL_SENS = "vol_sens"
        private const val KEY_BRIGHT_SENS = "bright_sens"
        private const val KEY_THEME_NAME = "theme_name"
        private const val KEY_THEME_60 = "theme_60"
        private const val KEY_THEME_30 = "theme_30"
        private const val KEY_THEME_10 = "theme_10"
        private const val KEY_BG_IMAGE = "bg_image_uri"
        private const val KEY_BG_DIM = "bg_dim"
        private const val KEY_SUB_SIZE = "sub_size"
        private const val KEY_SUB_COLOR = "sub_color"
        private const val KEY_SUB_BG_ALPHA = "sub_bg_alpha"
        private const val KEY_SUB_PADDING = "sub_padding"
    }
}
