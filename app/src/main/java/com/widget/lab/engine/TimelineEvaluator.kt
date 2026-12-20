package com.widget.lab.engine

/**
 * Evaluates keyframe animations for any layer property (Section 8.5 & 9.6).
 */
object TimelineEvaluator {
    fun applyEasing(t: Float, easing: String): Float {
        val x = t.coerceIn(0f, 1f)
        return when (easing) {
            "ease-in" -> x * x
            "ease-out" -> 1f - (1f - x) * (1f - x)
            "ease-in-out" -> if (x < 0.5f) 2f * x * x else 1f - ((-2f * x + 2f) * (-2f * x + 2f)) / 2f
            else -> x
        }
    }

    fun mapLoopTime(rawT: Float, loop: String): Float = when (loop) {
        "none" -> rawT.coerceIn(0f, 1f)
        "pingpong" -> {
            val cycle = rawT % 2f
            val normalized = if (cycle < 0f) cycle + 2f else cycle
            if (normalized <= 1f) normalized else 2f - normalized
        }
        else -> {
            val m = rawT % 1f
            if (m < 0f) m + 1f else m
        }
    }

    fun evaluateNumber(
        anim: LayerAnimation,
        progress: Float,
        params: Map<String, ParamDefinition>,
        overrides: Map<String, Any>,
        fallback: Float,
    ): Float {
        val t = mapLoopTime(progress, anim.loop)
        if (anim.keys.isEmpty()) return fallback
        val keys = anim.keys.sortedBy { it.t }
        if (t <= keys.first().t) {
            return ExpressionResolver.resolveNumber(keys.first().rawValue, params, overrides, fallback)
        }
        if (t >= keys.last().t) {
            return ExpressionResolver.resolveNumber(keys.last().rawValue, params, overrides, fallback)
        }
        for (i in 0 until keys.lastIndex) {
            val a = keys[i]
            val b = keys[i + 1]
            if (t in a.t..b.t) {
                val span = (b.t - a.t).takeIf { it > 0f } ?: return ExpressionResolver.resolveNumber(b.rawValue, params, overrides, fallback)
                val localT = applyEasing((t - a.t) / span, anim.easing)
                val va = ExpressionResolver.resolveNumber(a.rawValue, params, overrides, fallback)
                val vb = ExpressionResolver.resolveNumber(b.rawValue, params, overrides, fallback)
                return va + (vb - va) * localT
            }
        }
        return fallback
    }

    fun evaluateColor(
        anim: LayerAnimation,
        progress: Float,
        params: Map<String, ParamDefinition>,
        overrides: Map<String, Any>,
        fallback: Int,
    ): Int {
        val t = mapLoopTime(progress, anim.loop)
        if (anim.keys.isEmpty()) return fallback
        val keys = anim.keys.sortedBy { it.t }
        if (t <= keys.first().t) {
            return ExpressionResolver.resolveColor(keys.first().rawValue.toString(), params, overrides, fallback)
        }
        if (t >= keys.last().t) {
            return ExpressionResolver.resolveColor(keys.last().rawValue.toString(), params, overrides, fallback)
        }
        for (i in 0 until keys.lastIndex) {
            val a = keys[i]
            val b = keys[i + 1]
            if (t in a.t..b.t) {
                val span = (b.t - a.t).takeIf { it > 0f } ?: return ExpressionResolver.resolveColor(b.rawValue.toString(), params, overrides, fallback)
                val localT = applyEasing((t - a.t) / span, anim.easing)
                val ca = ExpressionResolver.resolveColor(a.rawValue.toString(), params, overrides, fallback)
                val cb = ExpressionResolver.resolveColor(b.rawValue.toString(), params, overrides, fallback)
                return ColorParser.lerp(ca, cb, localT)
            }
        }
        return fallback
    }
}
