package com.widget.lab.engine

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import kotlin.math.ceil

/**
 * Safe `$param` and `{source.path}` binding resolver (Section 9.3 & 9.4).
 * Strictly no arithmetic or code execution.
 */
object ExpressionResolver {
    val BINDING_REGEX = Regex("\\{([a-zA-Z_][a-zA-Z0-9_.]*)(?:\\|([a-zA-Z_]+))?\\}")

    private val ALLOWED_SOURCES = mapOf(
        "github" to setOf(
            "user",
            "streak.current",
            "streak.longest",
            "total",
            "today",
            "days",
            "stale",
        ),
        "setting" to setOf("github_user"),
        "time" to setOf("hour", "minute", "second", "date", "weekday"),
        "battery" to setOf("level", "charging"),
    )

    fun isKnownBinding(path: String): Boolean {
        val parts = path.split(".", limit = 2)
        if (parts.size != 2) return false
        val fields = ALLOWED_SOURCES[parts[0]] ?: return false
        return parts[1] in fields
    }

    fun bindingRootSource(path: String): String = path.substringBefore(".")

    fun isKnownSourceName(name: String): Boolean = name in ALLOWED_SOURCES.keys

    fun isParamRef(value: Any?): Boolean = value is String && value.startsWith("$") && value.length > 1

    fun paramName(value: String): String = value.removePrefix("$")

    fun resolveNumber(
        raw: Any?,
        params: Map<String, ParamDefinition>,
        overrides: Map<String, Any>,
        fallback: Float = 0f,
    ): Float {
        if (raw == null) return fallback
        if (raw is Number) return raw.toFloat()
        if (raw is String && raw.startsWith("$")) {
            val key = paramName(raw)
            val resolved = overrides[key] ?: params[key]?.defaultRaw
            return when (resolved) {
                is Number -> resolved.toFloat()
                is String -> resolved.toFloatOrNull() ?: fallback
                else -> fallback
            }
        }
        return (raw as? String)?.toFloatOrNull() ?: fallback
    }

    fun resolveBool(
        raw: Any?,
        params: Map<String, ParamDefinition>,
        overrides: Map<String, Any>,
        fallback: Boolean = false,
    ): Boolean {
        if (raw == null) return fallback
        if (raw is Boolean) return raw
        if (raw is String && raw.startsWith("$")) {
            val key = paramName(raw)
            val resolved = overrides[key] ?: params[key]?.defaultRaw
            return when (resolved) {
                is Boolean -> resolved
                is String -> resolved.equals("true", ignoreCase = true)
                else -> fallback
            }
        }
        return fallback
    }

    fun resolveColor(
        raw: String?,
        params: Map<String, ParamDefinition>,
        overrides: Map<String, Any>,
        fallback: Int,
    ): Int {
        if (raw == null) return fallback
        if (raw.startsWith("$")) {
            val key = paramName(raw)
            val resolved = (overrides[key] ?: params[key]?.defaultRaw)?.toString()
            return if (resolved != null) ColorParser.parse(resolved, fallback) else fallback
        }
        return ColorParser.parse(raw, fallback)
    }

    fun resolveText(
        template: String,
        params: Map<String, ParamDefinition>,
        overrides: Map<String, Any>,
        data: WidgetRuntimeData,
    ): String {
        // Whole-string param reference
        if (template.startsWith("$") && !template.contains(" ")) {
            val key = paramName(template)
            val resolved = overrides[key] ?: params[key]?.defaultRaw
            if (resolved != null) return resolved.toString()
        }
        // Inline {source.path} bindings
        return BINDING_REGEX.replace(template) { match ->
            val path = match.groupValues[1]
            val format = match.groupValues.getOrNull(2).orEmpty()
            val value = lookupBinding(path, data)
            if (format == "number" && value is Number) {
                formatNumber(value)
            } else {
                value?.toString() ?: "—"
            }
        }
    }

    fun lookupBinding(path: String, data: WidgetRuntimeData): Any? {
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = data.timeEpochMillis }
        return when (path) {
            "setting.github_user" -> data.githubUser.ifBlank { "—" }
            "github.user" -> data.github?.user ?: data.githubUser.ifBlank { "—" }
            "github.streak.current" -> data.github?.streak?.current ?: 0
            "github.streak.longest" -> data.github?.streak?.longest ?: 0
            "github.total" -> data.github?.total ?: 0
            "github.today" -> data.github?.today ?: 0
            "github.stale" -> if (data.github?.stale == true) "قديم" else ""
            "github.days" -> data.github?.days ?: emptyList<ContributionDay>()
            "time.hour" -> String.format(java.util.Locale.US, "%02d", cal.get(java.util.Calendar.HOUR_OF_DAY))
            "time.minute" -> String.format(java.util.Locale.US, "%02d", cal.get(java.util.Calendar.MINUTE))
            "time.second" -> String.format(java.util.Locale.US, "%02d", cal.get(java.util.Calendar.SECOND))
            "time.date" -> String.format(
                java.util.Locale.US,
                "%04d-%02d-%02d",
                cal.get(java.util.Calendar.YEAR),
                cal.get(java.util.Calendar.MONTH) + 1,
                cal.get(java.util.Calendar.DAY_OF_MONTH),
            )
            "time.weekday" -> arabicWeekday(cal.get(java.util.Calendar.DAY_OF_WEEK))
            "battery.level" -> data.batteryLevel
            "battery.charging" -> if (data.batteryCharging) "يشحن" else "بطارية"
            else -> null
        }
    }

    private fun arabicWeekday(dayOfWeek: Int): String = when (dayOfWeek) {
        java.util.Calendar.SUNDAY -> "الأحد"
        java.util.Calendar.MONDAY -> "الاثنين"
        java.util.Calendar.TUESDAY -> "الثلاثاء"
        java.util.Calendar.WEDNESDAY -> "الأربعاء"
        java.util.Calendar.THURSDAY -> "الخميس"
        java.util.Calendar.FRIDAY -> "الجمعة"
        java.util.Calendar.SATURDAY -> "السبت"
        else -> ""
    }

    private fun formatNumber(n: Number): String = when (n) {
        is Float, is Double -> java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(n.toDouble())
        else -> java.text.NumberFormat.getIntegerInstance(java.util.Locale.US).format(n.toLong())
    }

    /**
     * Merges user param overrides back into a copy of the spec JSON for export (F12).
     */
    fun exportWithOverrides(specJson: String, overrides: Map<String, Any>): String {
        if (overrides.isEmpty()) return specJson
        return try {
            val root = JSONObject(specJson)
            val paramsObj = root.optJSONObject("params") ?: return specJson
            for ((key, value) in overrides) {
                val def = paramsObj.optJSONObject(key) ?: continue
                when (value) {
                    is Boolean -> def.put("default", value)
                    is Number -> def.put("default", value)
                    is String -> def.put("default", value)
                }
            }
            root.toString(2)
        } catch (_: JSONException) {
            specJson
        }
    }

    /**
     * Helper to serialize JSON overrides map cleanly.
     */
    fun encodeOverrides(overrides: Map<String, Any>): String {
        val obj = JSONObject()
        for ((k, v) in overrides) {
            obj.put(k, v)
        }
        return obj.toString()
    }

    fun decodeOverrides(json: String?): Map<String, Any> {
        if (json.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(json)
            val out = LinkedHashMap<String, Any>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = obj.opt(k)
                if (v != null && v != JSONObject.NULL) out[k] = v
            }
            out
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun computeFrameCount(spec: WidgetSpec, maxFrames: Int, overrideFps: Int? = null): Int {
        val effectiveFps = (overrideFps ?: spec.animation.fps).coerceIn(1, EngineLimits.MAX_FPS)
        val hasAnim = spec.layers.any { it.common.anim.isNotEmpty() || it is LayerSpec.Snake }
        if (!hasAnim) return 1
        return ceil(spec.animation.duration.coerceAtLeast(0.5f) * effectiveFps)
            .toInt()
            .coerceIn(1, maxFrames.coerceAtLeast(1))
    }

    fun toJsonArrayOrEmpty(list: List<String>): JSONArray = JSONArray().apply { list.forEach { put(it) } }
}
