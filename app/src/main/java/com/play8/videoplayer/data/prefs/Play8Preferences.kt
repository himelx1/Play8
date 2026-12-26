package com.play8.videoplayer.data.prefs

import android.content.Context
import com.play8.videoplayer.data.model.SortOption
import com.play8.videoplayer.data.model.SubtitleStyle
import java.security.MessageDigest

class Play8Preferences(context: Context) {
    private val prefs = context.getSharedPreferences("play8_prefs", Context.MODE_PRIVATE)

    fun hasVaultPin(): Boolean = !prefs.getString(KEY_VAULT_PIN, null).isNullOrEmpty()
    fun setVaultPin(pin: String) { prefs.edit().putString(KEY_VAULT_PIN, sha256(pin)).apply() }
    fun verifyVaultPin(pin: String): Boolean = prefs.getString(KEY_VAULT_PIN, null) == sha256(pin)

    fun getSortOption(): SortOption {
        val name = prefs.getString(KEY_SORT, SortOption.DATE_DESC.name)
        return SortOption.entries.firstOrNull { it.name == name } ?: SortOption.DATE_DESC
    }
    fun setSortOption(option: SortOption) { prefs.edit().putString(KEY_SORT, option.name).apply() }

    fun isGridMode(): Boolean = prefs.getBoolean(KEY_GRID_MODE, false)
    fun setGridMode(grid: Boolean) { prefs.edit().putBoolean(KEY_GRID_MODE, grid).apply() }

    fun isAutoPlayNext(): Boolean = prefs.getBoolean(KEY_AUTO_PLAY_NEXT, true)
    fun setAutoPlayNext(enabled: Boolean) { prefs.edit().putBoolean(KEY_AUTO_PLAY_NEXT, enabled).apply() }

    fun isBgAudioWhenScreenOff(): Boolean = prefs.getBoolean(KEY_BG_AUDIO_SCREEN_OFF, true)
    fun setBgAudioWhenScreenOff(enabled: Boolean) { prefs.edit().putBoolean(KEY_BG_AUDIO_SCREEN_OFF, enabled).apply() }

    fun getDefaultSpeed(): Float = prefs.getFloat(KEY_DEFAULT_SPEED, 1f)
    fun setDefaultSpeed(speed: Float) { prefs.edit().putFloat(KEY_DEFAULT_SPEED, speed).apply() }

    fun getSubtitleStyle(): SubtitleStyle {
        return SubtitleStyle(
            fontSizeSp = prefs.getFloat(KEY_SUB_SIZE, 18f),
            textColorArgb = prefs.getLong(KEY_SUB_COLOR, 0xFFFFFFFF),
            bgAlpha = prefs.getFloat(KEY_SUB_BG_ALPHA, 0.55f),
            bottomPaddingDp = prefs.getFloat(KEY_SUB_PADDING, 44f),
            syncDelayMs = prefs.getLong(KEY_SUB_DELAY, 0L)
        )
    }

    fun setSubtitleStyle(style: SubtitleStyle) {
        prefs.edit()
            .putFloat(KEY_SUB_SIZE, style.fontSizeSp)
            .putLong(KEY_SUB_COLOR, style.textColorArgb)
            .putFloat(KEY_SUB_BG_ALPHA, style.bgAlpha)
            .putFloat(KEY_SUB_PADDING, style.bottomPaddingDp)
            .putLong(KEY_SUB_DELAY, style.syncDelayMs)
            .apply()
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val KEY_VAULT_PIN = "vault_pin_hash"
        private const val KEY_SORT = "sort_option"
        private const val KEY_GRID_MODE = "grid_mode"
        private const val KEY_AUTO_PLAY_NEXT = "auto_play_next"
        private const val KEY_BG_AUDIO_SCREEN_OFF = "bg_audio_screen_off"
        private const val KEY_DEFAULT_SPEED = "default_speed"
        private const val KEY_SUB_SIZE = "sub_size"
        private const val KEY_SUB_COLOR = "sub_color"
        private const val KEY_SUB_BG_ALPHA = "sub_bg_alpha"
        private const val KEY_SUB_PADDING = "sub_padding"
        private const val KEY_SUB_DELAY = "sub_delay"
    }
}
