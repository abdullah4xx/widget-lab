package com.widget.lab.engine

import android.graphics.Path

/**
 * Safe subset SVG path parser supporting M, L, H, V, C, Q, Z (and relative lowercase variants).
 * Enforces EngineLimits.MAX_SVG_COMMANDS (Section 9.8).
 */
object SvgPathParser {
    private val TOKEN_REGEX = Regex("[a-zA-Z]|[-+]?(?:\\d+\\.?\\d*|\\.\\d+)(?:[eE][-+]?\\d+)?")

    fun countCommands(d: String): Int {
        var count = 0
        for (ch in d) {
            if (ch.isLetter()) count++
        }
        return count
    }

    fun parse(d: String): Path {
        val path = Path()
        val tokens = TOKEN_REGEX.findAll(d).map { it.value }.toList()
        if (tokens.isEmpty()) return path

        var i = 0
        var cmd = 'M'
        var cx = 0f
        var cy = 0f
        var startX = 0f
        var startY = 0f
        var commandCount = 0

        fun nextFloat(): Float? = if (i < tokens.size) tokens[i].toFloatOrNull()?.also { i++ } else null
        fun hasNumber(): Boolean = i < tokens.size && !tokens[i].singleOrNull().let { it != null && it.isLetter() }

        while (i < tokens.size && commandCount < EngineLimits.MAX_SVG_COMMANDS) {
            val tok = tokens[i]
            if (tok.length == 1 && tok[0].isLetter()) {
                cmd = tok[0]
                i++
            }
            commandCount++
            when (cmd) {
                'M' -> {
                    val x = nextFloat() ?: break
                    val y = nextFloat() ?: break
                    path.moveTo(x, y)
                    cx = x; cy = y; startX = x; startY = y
                    cmd = 'L'
                }
                'm' -> {
                    val dx = nextFloat() ?: break
                    val dy = nextFloat() ?: break
                    cx += dx; cy += dy
                    path.moveTo(cx, cy)
                    startX = cx; startY = cy
                    cmd = 'l'
                }
                'L' -> {
                    val x = nextFloat() ?: break
                    val y = nextFloat() ?: break
                    path.lineTo(x, y)
                    cx = x; cy = y
                }
                'l' -> {
                    val dx = nextFloat() ?: break
                    val dy = nextFloat() ?: break
                    cx += dx; cy += dy
                    path.lineTo(cx, cy)
                }
                'H' -> {
                    val x = nextFloat() ?: break
                    path.lineTo(x, cy)
                    cx = x
                }
                'h' -> {
                    val dx = nextFloat() ?: break
                    cx += dx
                    path.lineTo(cx, cy)
                }
                'V' -> {
                    val y = nextFloat() ?: break
                    path.lineTo(cx, y)
                    cy = y
                }
                'v' -> {
                    val dy = nextFloat() ?: break
                    cy += dy
                    path.lineTo(cx, cy)
                }
                'C' -> {
                    val x1 = nextFloat() ?: break
                    val y1 = nextFloat() ?: break
                    val x2 = nextFloat() ?: break
                    val y2 = nextFloat() ?: break
                    val x = nextFloat() ?: break
                    val y = nextFloat() ?: break
                    path.cubicTo(x1, y1, x2, y2, x, y)
                    cx = x; cy = y
                }
                'c' -> {
                    val x1 = cx + (nextFloat() ?: break)
                    val y1 = cy + (nextFloat() ?: break)
                    val x2 = cx + (nextFloat() ?: break)
                    val y2 = cy + (nextFloat() ?: break)
                    val x = cx + (nextFloat() ?: break)
                    val y = cy + (nextFloat() ?: break)
                    path.cubicTo(x1, y1, x2, y2, x, y)
                    cx = x; cy = y
                }
                'Q' -> {
                    val x1 = nextFloat() ?: break
                    val y1 = nextFloat() ?: break
                    val x = nextFloat() ?: break
                    val y = nextFloat() ?: break
                    path.quadTo(x1, y1, x, y)
                    cx = x; cy = y
                }
                'q' -> {
                    val x1 = cx + (nextFloat() ?: break)
                    val y1 = cy + (nextFloat() ?: break)
                    val x = cx + (nextFloat() ?: break)
                    val y = cy + (nextFloat() ?: break)
                    path.quadTo(x1, y1, x, y)
                    cx = x; cy = y
                }
                'Z', 'z' -> {
                    path.close()
                    cx = startX; cy = startY
                }
                else -> {
                    // Skip unrecognized command arguments safely
                    while (hasNumber()) i++
                }
            }
        }
        return path
    }
}
