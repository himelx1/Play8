package com.play8.videoplayer.util

import android.graphics.Color as AndroidColor
import com.play8.videoplayer.data.model.ThemePalette
import kotlin.random.Random

object ThemeGenerator {
    // Generates harmonious, high-contrast 60 / 30 / 10 palettes respecting locked slots!
    fun generate(
        current: ThemePalette,
        lock60: Boolean,
        lock30: Boolean,
        lock10: Boolean
    ): ThemePalette {
        val baseHue = if (lock10) hueOf(current.accent10) else Random.nextFloat() * 360f
        val new60 = if (lock60) current.dominant60 else hsvToArgb(baseHue, Random.nextFloat() * 0.25f + 0.08f, Random.nextFloat() * 0.06f + 0.04f)
        val new30 = if (lock30) current.secondary30 else hsvToArgb(baseHue, Random.nextFloat() * 0.22f + 0.14f, Random.nextFloat() * 0.08f + 0.16f)
        val new10 = if (lock10) current.accent10 else {
            // Vivid high-contrast accent (sat 0.72–0.95, val 0.78–0.98)
            hsvToArgb(baseHue, Random.nextFloat() * 0.23f + 0.72f, Random.nextFloat() * 0.20f + 0.78f)
        }
        return ThemePalette("Custom 60/30/10", new60, new30, new10)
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
