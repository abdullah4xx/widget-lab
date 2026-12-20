package com.widget.lab.engine

/**
 * Generates minimal, concise prompts focused strictly on supported languages,
 * file format (`widget-spec` v1 JSON), available data bindings, and device limits.
 */
object PromptBuilder {
    fun buildModelPrompt(
        userRequest: String,
        maxFrames: Int,
        maxFps: Int,
        enabledSources: Set<String>,
        @Suppress("UNUSED_PARAMETER") includeSnakeExample: Boolean = false,
    ): String {
        val sourcesText = buildString {
            if ("github" in enabledSources) {
                appendLine("- github.days, github.user, github.streak.current, github.streak.longest, github.total, github.today, github.stale")
            }
            if ("time" in enabledSources) {
                appendLine("- time.hour, time.minute, time.second, time.date, time.weekday")
            }
            if ("battery" in enabledSources) {
                appendLine("- battery.level, battery.charging")
            }
            appendLine("- setting.github_user")
        }.trimEnd()

        val requestSection = userRequest.trim().takeIf { it.isNotEmpty() }?.let {
            "\n# Request\n$it"
        } ?: ""

        return """
Output ONLY one valid JSON object in a single ```json code block. No extra text or comments.

# Languages & Formats
- File format: "widget-spec" version 1 (`.widget.json` or `.widgetpack` zip with `assets/`)
- Spec language: strict JSON (declarative data only — no JS, Kotlin, HTML, scripts, or external URLs)
- Vector paths: SVG path subset (`M`, `L`, `H`, `V`, `C`, `Q`, `Z`)
- Colors: `#RGB`, `#RRGGBB`, `#RRGGBBAA`, `transparent`, or `${'$'}param`
- Bindings: `${'$'}param` for params, `{source.path}` for live data (no expressions/math)
- Text: UTF-8 (supports Arabic RTL via `"dir": "rtl"|"ltr"|"auto"`)

# Structure (widget-spec v1)
Required root: `format` ("widget-spec"), `version` (1), `name` (<=60), `size` (`{cols:1..6, rows:1..6}`), `layers` (array).
Optional root: `description`, `canvas` (`{w,h}`), `fit`, `background`, `opaque`, `onTap` (`open_app`|`refresh`|`none`), `animation` (`{fps,duration,loop}`), `params`, `data`.
Layer types: `rect`, `ellipse`, `line`, `path`, `text`, `image`, `grid`, `snake`.
Animation props: `opacity`, `x`, `y`, `scale`, `rotation`, `color`.
Param types: `color`, `number`, `text`, `bool`, `choice`.

# Available Data Sources
$sourcesText

# Limits
- max layers: ${EngineLimits.MAX_LAYERS}, max canvas: ${EngineLimits.MAX_CANVAS_DIM}x${EngineLimits.MAX_CANVAS_DIM}, max params: ${EngineLimits.MAX_PARAMS}
- animation: fps <= $maxFps, at most $maxFrames frames
$requestSection
""".trimIndent()
    }

    /**
     * Error-fixing prompt matching Section 11.4.
     */
    fun buildFixErrorsPrompt(errors: List<ValidationIssue>, previousJson: String): String {
        val list = errors.joinToString("\n") { "- `${it.path}` [${it.code}]: ${it.message}" }
        return """
Fix ONLY the validation errors below and return the full corrected JSON in one ```json block.

# Errors
$list

# Previous JSON
```json
$previousJson
```
""".trimIndent()
    }
}
