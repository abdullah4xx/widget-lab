package com.example.data

import com.example.engine.SpecMeta
import com.example.engine.WidgetSpec

enum class ThemeMode(val wire: String, val labelAr: String) {
    SYSTEM("system", "النظام"),
    LIGHT("light", "فاتح"),
    DARK("dark", "داكن");

    companion object {
        fun fromWire(raw: String?): ThemeMode =
            entries.firstOrNull { it.wire == raw } ?: DARK
    }
}

/**
 * Stored representation of an imported widget in `filesDir/widgets/<id>/`.
 */
data class ImportedWidget(
    val id: String,
    val displayName: String,
    val specJson: String,
    val overrides: Map<String, Any>,
    val meta: SpecMeta,
    val spec: WidgetSpec,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val isBuiltIn: Boolean = false,
)

/**
 * User-configurable settings stored in SharedPreferences.
 */
data class AppSettings(
    val githubUser: String = "",
    val refreshIntervalMin: Int = 30,
    val maxFrames: Int = 16,
    val maxFps: Int = 4,
    val resolutionScale: Float = 1.0f,
    val safetyFactor: Float = 0.55f,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val useDynamicColor: Boolean = false,
    val language: String = "ar",
)

data class DiagnosticLogEntry(
    val timestampMillis: Long,
    val level: String, // INFO, WARN, ERROR
    val message: String,
)
