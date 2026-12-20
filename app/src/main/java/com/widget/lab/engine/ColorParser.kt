package com.widget.lab.engine

import android.graphics.Color
import kotlin.math.roundToInt

/**
 * Strict color parser supporting #RGB, #RRGGBB, #RRGGBBAA, and "transparent" (Section 8.3).
 */
object ColorParser {
    private val HEX_REGEX = Regex("^#([0-9a-fA-F]{3}|[0-9a-fA-F]{6}|[0-9a-fA-F]{8})$")

    fun isValid(raw: String): Boolean {
        val trimmed = raw.trim()
        return trimmed.equals("transparent", ignoreCase = true) || HEX_REGEX.matches(trimmed)
    }

    /**
     * Converts spec color string (#RGB, #RRGGBB, #RRGGBBAA, transparent) into Android ARGB int.
     * Note: CSS/spec #RRGGBBAA places alpha LAST, whereas Android Color int places alpha FIRST.
     */
    fun parse(raw: String, fallback: Int = Color.TRANSPARENT): Int {
        val trimmed = raw.trim()
        if (trimmed.equals("transparent", ignoreCase = true)) return Color.TRANSPARENT
        if (!HEX_REGEX.matches(trimmed)) return fallback
        val hex = trimmed.substring(1)
        return try {
            when (hex.length) {
                3 -> {
                    val r = hex[0].toString().repeat(2).toInt(16)
                    val g = hex[1].toString().repeat(2).toInt(16)
                    val b = hex[2].toString().repeat(2).toInt(16)
                    Color.argb(255, r, g, b)
                }
                6 -> {
                    val r = hex.substring(0, 2).toInt(16)
                    val g = hex.substring(2, 4).toInt(16)
                    val b = hex.substring(4, 6).toInt(16)
                    Color.argb(255, r, g, b)
                }
                8 -> {
                    val r = hex.substring(0, 2).toInt(16)
                    val g = hex.substring(2, 4).toInt(16)
                    val b = hex.substring(4, 6).toInt(16)
                    val a = hex.substring(6, 8).toInt(16)
                    Color.argb(a, r, g, b)
                }
                else -> fallback
            }
        } catch (_: NumberFormatException) {
            fallback
        }
    }

    fun toHex(color: Int, includeAlpha: Boolean = false): String {
        val a = Color.alpha(color)
        val r = Color.red(color)
        val g = Color.green(color)
        val b = Color.blue(color)
        return if (includeAlpha || a < 255) {
            String.format(java.util.Locale.US, "#%02X%02X%02X%02X", r, g, b, a)
        } else {
            String.format(java.util.Locale.US, "#%02X%02X%02X", r, g, b)
        }
    }

    fun lerp(from: Int, to: Int, fraction: Float): Int {
        val t = fraction.coerceIn(0f, 1f)
        val a = (Color.alpha(from) + (Color.alpha(to) - Color.alpha(from)) * t).roundToInt().coerceIn(0, 255)
        val r = (Color.red(from) + (Color.red(to) - Color.red(from)) * t).roundToInt().coerceIn(0, 255)
        val g = (Color.green(from) + (Color.green(to) - Color.green(from)) * t).roundToInt().coerceIn(0, 255)
        val b = (Color.blue(from) + (Color.blue(to) - Color.blue(from)) * t).roundToInt().coerceIn(0, 255)
        return Color.argb(a, r, g, b)
    }

    fun applyAlpha(color: Int, alphaMultiplier: Float): Int {
        val a = (Color.alpha(color) * alphaMultiplier.coerceIn(0f, 1f)).roundToInt().coerceIn(0, 255)
        return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
    }
}
