package com.play8.videoplayer.util

import android.graphics.Color as AndroidColor
import com.play8.videoplayer.data.model.ThemePalette
import kotlin.random.Random

object ThemeGenerator {
    // Generates harmonious, high-contrast 60 / 30 / 10 palettes (Light or Dark) respecting locked slots!
    fun generate(
        current: ThemePalette,
        lock60: Boolean,
        lock30: Boolean,
        lock10: Boolean,
        isLight: Boolean = current.isLight
    ): ThemePalette {
        val baseHue = when {
            lock10 -> hueOf(current.accent10)
            lock60 -> hueOf(current.dominant60)
            else -> Random.nextFloat() * 360f
        }
        val new60 = if (lock60) current.dominant60 else {
            if (isLight) hsvToArgb(baseHue, Random.nextFloat() * 0.08f + 0.02f, Random.nextFloat() * 0.04f + 0.94f)
            else hsvToArgb(baseHue, Random.nextFloat() * 0.24f + 0.08f, Random.nextFloat() * 0.06f + 0.04f)
        }
        val new30 = if (lock30) current.secondary30 else {
            if (isLight) hsvToArgb(baseHue, Random.nextFloat() * 0.06f + 0.01f, 0.99f)
            else hsvToArgb(baseHue, Random.nextFloat() * 0.20f + 0.14f, Random.nextFloat() * 0.08f + 0.14f)
        }
        val new10 = if (lock10) current.accent10 else {
            if (isLight) hsvToArgb(baseHue, Random.nextFloat() * 0.22f + 0.72f, Random.nextFloat() * 0.22f + 0.56f)
            else hsvToArgb(baseHue, Random.nextFloat() * 0.23f + 0.72f, Random.nextFloat() * 0.20f + 0.78f)
        }
        return ThemePalette(
            name = if (isLight) "Custom Light" else "Custom Dark",
            dominant60 = new60,
            secondary30 = new30,
            accent10 = new10,
            isLight = isLight
        )
    }

    fun parseHex(raw: String): Long? {
        val cleaned = raw.trim().removePrefix("#").uppercase()
        if (cleaned.length != 6 || !cleaned.all { it in '0'..'9' || it in 'A'..'F' }) return null
        return runCatching { ("FF$cleaned").toLong(16) }.getOrNull()
    }

    private fun hueOf(argb: Long): Float {
        val hsv = FloatArray(3)
        AndroidColor.colorToHSV(argb.toInt(), hsv)
        return hsv[0]
    }

    private fun hsvToArgb(h: Float, s: Float, v: Float): Long {
        val intColor = AndroidColor.HSVToColor(floatArrayOf(h, s.coerceIn(0f, 1f), v.coerceIn(0f, 1f)))
        return intColor.toLong() and 0xFFFFFFFFL
    }
}
