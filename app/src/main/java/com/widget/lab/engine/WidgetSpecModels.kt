package com.widget.lab.engine

/**
 * Core data models for Widget Lab `widget-spec` v1 format.
 * Kept pure Kotlin with zero execution logic: specs are strictly declarative data (Section 12).
 */
object EngineLimits {
    const val ENGINE_VERSION = "1.0.0-kt"
    const val SUPPORTED_SPEC_VERSION = 1
    const val MAX_JSON_BYTES = 512 * 1024 // 512 KB
    const val MAX_PACK_UNCOMPRESSED_BYTES = 8L * 1024L * 1024L // 8 MB
    const val MAX_PACK_ENTRIES = 64
    const val MAX_LAYERS = 200
    const val MAX_CANVAS_DIM = 2048
    const val MAX_FPS = 30
    const val MAX_TEXT_LENGTH = 200
    const val MAX_PARAMS = 50
    const val MAX_SVG_COMMANDS = 2000
    const val MAX_NAME_LENGTH = 60
    const val MAX_DESCRIPTION_LENGTH = 240
    const val MAX_RESPONSE_BYTES = 2 * 1024 * 1024 // 2 MB HTTP guard
}

enum class FitMode(val wireName: String) {
    CONTAIN("contain"),
    COVER("cover"),
    STRETCH("stretch");

    companion object {
        fun fromWire(value: String?): FitMode? = entries.firstOrNull { it.wireName == value }
    }
}

enum class OnTapAction(val wireName: String) {
    OPEN_APP("open_app"),
    REFRESH("refresh"),
    NONE("none");

    companion object {
        fun fromWire(value: String?): OnTapAction? = entries.firstOrNull { it.wireName == value }
    }
}

enum class ParamType(val wireName: String) {
    COLOR("color"),
    NUMBER("number"),
    TEXT("text"),
    BOOL("bool"),
    CHOICE("choice");

    companion object {
        fun fromWire(value: String?): ParamType? = entries.firstOrNull { it.wireName == value }
    }
}

data class WidgetSize(val cols: Int, val rows: Int)
data class WidgetCanvas(val w: Float, val h: Float)

data class AnimationConfig(
    val fps: Int = 4,
    val duration: Float = 8f,
    val loop: Boolean = true,
)

data class ParamDefinition(
    val key: String,
    val type: ParamType,
    val label: String,
    val defaultRaw: Any,
    val min: Double? = null,
    val max: Double? = null,
    val step: Double? = null,
    val maxLength: Int? = null,
    val options: List<String> = emptyList(),
)

data class GradientStop(val offset: Float, val colorRef: String)

sealed interface FillSpec {
    data class Solid(val colorRef: String) : FillSpec
    data class LinearGradient(val angle: Float, val stops: List<GradientStop>) : FillSpec
    data class RadialGradient(val stops: List<GradientStop>) : FillSpec
}

data class AnimKeyframe(val t: Float, val rawValue: Any)

data class LayerAnimation(
    val prop: String,
    val keys: List<AnimKeyframe>,
    val easing: String = "linear",
    val loop: String = "repeat",
)

data class ClipSpec(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val radius: Float = 0f,
)

data class LayerCommon(
    val id: String? = null,
    val opacity: Any = 1.0,
    val x: Any = 0.0,
    val y: Any = 0.0,
    val scale: Any = 1.0,
    val rotation: Any = 0.0,
    val anim: List<LayerAnimation> = emptyList(),
    val clip: ClipSpec? = null,
)

data class GridCellConfig(
    val size: Any = 12.0,
    val gap: Any = 3.0,
    val radius: Any = 2.5,
)

sealed interface LayerSpec {
    val common: LayerCommon

    data class Rect(
        override val common: LayerCommon,
        val w: Any,
        val h: Any,
        val radius: Any = 0.0,
        val fill: FillSpec? = null,
        val stroke: String? = null,
        val strokeWidth: Any = 0.0,
    ) : LayerSpec

    data class Ellipse(
        override val common: LayerCommon,
        val w: Any,
        val h: Any,
        val fill: FillSpec? = null,
        val stroke: String? = null,
        val strokeWidth: Any = 0.0,
    ) : LayerSpec

    data class Line(
        override val common: LayerCommon,
        val x2: Any,
        val y2: Any,
        val stroke: String,
        val strokeWidth: Any = 1.0,
        val cap: String = "butt",
    ) : LayerSpec

    data class Path(
        override val common: LayerCommon,
        val d: String,
        val fill: FillSpec? = null,
        val stroke: String? = null,
        val strokeWidth: Any = 0.0,
    ) : LayerSpec

    data class Text(
        override val common: LayerCommon,
        val text: String,
        val font: String = "sans",
        val size: Any = 14.0,
        val weight: String = "normal",
        val color: String = "#FFFFFF",
        val align: String = "start",
        val dir: String = "auto",
        val overflow: String = "ellipsis",
        val maxWidth: Any? = null,
    ) : LayerSpec

    data class Image(
        override val common: LayerCommon,
        val src: String,
        val w: Any,
        val h: Any,
        val fit: FitMode = FitMode.CONTAIN,
    ) : LayerSpec

    data class Grid(
        override val common: LayerCommon,
        val source: String,
        val weeks: Any = 14,
        val cell: GridCellConfig = GridCellConfig(),
        val colors: List<String> = listOf("#161B22", "#0E4429", "#006D32", "#26A641", "#39D353"),
        val emptyColor: String? = null,
    ) : LayerSpec

    data class Snake(
        override val common: LayerCommon,
        val eats: String,
        val segments: Any = 4,
        val color: String? = "#E5484D",
        val colors: List<String> = emptyList(),
        val shrink: Any = 0.15,
        val speed: Any = 1.0,
    ) : LayerSpec
}

data class WidgetSpec(
    val format: String,
    val version: Int,
    val name: String,
    val description: String = "",
    val size: WidgetSize,
    val canvas: WidgetCanvas,
    val fit: FitMode = FitMode.CONTAIN,
    val background: String? = null,
    val opaque: Boolean = false,
    val animation: AnimationConfig = AnimationConfig(),
    val params: Map<String, ParamDefinition> = emptyMap(),
    val dataSources: Map<String, Map<String, String>> = emptyMap(),
    val layers: List<LayerSpec> = emptyList(),
    val onTap: OnTapAction = OnTapAction.OPEN_APP,
)

data class ValidationIssue(
    val path: String,
    val code: String,
    val message: String,
)

data class SpecMeta(
    val name: String,
    val description: String,
    val cols: Int,
    val rows: Int,
    val canvasW: Float,
    val canvasH: Float,
    val layerCount: Int,
    val paramCount: Int,
    val hasAnimation: Boolean,
    val hasSnake: Boolean,
    val dataSources: List<String>,
)

data class ValidationResult(
    val ok: Boolean,
    val errors: List<ValidationIssue>,
    val warnings: List<ValidationIssue>,
    val meta: SpecMeta? = null,
    val spec: WidgetSpec? = null,
)

/**
 * Parsed GitHub contribution day & summary.
 */
data class ContributionDay(
    val date: String,
    val count: Int,
    val level: Int,
)

data class GithubStreak(
    val current: Int,
    val longest: Int,
)

data class GithubData(
    val user: String,
    val days: List<ContributionDay>,
    val streak: GithubStreak,
    val total: Int,
    val today: Int,
    val fetchedAtMillis: Long,
    val stale: Boolean = false,
)

/**
 * Runtime data context injected into ExpressionResolver & WidgetRenderer.
 */
data class WidgetRuntimeData(
    val githubUser: String = "",
    val github: GithubData? = null,
    val batteryLevel: Int = 100,
    val batteryCharging: Boolean = false,
    val timeEpochMillis: Long = System.currentTimeMillis(),
    val assets: Map<String, ByteArray> = emptyMap(),
)

/**
 * Device metrics snapshot used in diagnostics, frame budgeting, and prompt generation.
 */
data class DeviceMetrics(
    val screenWidthPx: Int,
    val screenHeightPx: Int,
    val density: Float,
    val densityDpi: Int,
    val primaryAbi: String,
    val supportedAbis: List<String>,
    val androidVersion: String,
    val sdkInt: Int,
    val manufacturer: String,
    val model: String,
    val defaultLauncher: String,
    val colorOsHint: String,
)

/**
 * Budget calculation matching Section 6.3:
 * bytes_per_frame = w * h * (4 for ARGB_8888, 2 for RGB_565)
 * budget_bytes    = 6 * Sw * Sh * safety
 * max_frames      = floor(budget_bytes / bytes_per_frame)
 */
data class FrameBudget(
    val widgetWidthPx: Int,
    val widgetHeightPx: Int,
    val bytesPerFrame: Long,
    val budgetBytes: Long,
    val maxFrames: Int,
    val isOpaqueRgb565: Boolean,
) {
    companion object {
        fun calculate(
            screenW: Int,
            screenH: Int,
            widgetW: Int,
            widgetH: Int,
            safety: Double = 0.5,
            opaque: Boolean = false,
        ): FrameBudget {
            val bytesPerPixel = if (opaque) 2L else 4L
            val safeW = widgetW.coerceAtLeast(1).toLong()
            val safeH = widgetH.coerceAtLeast(1).toLong()
            val bytesPerFrame = safeW * safeH * bytesPerPixel
            val budgetBytes = (6.0 * screenW.coerceAtLeast(1) * screenH.coerceAtLeast(1) * safety).toLong()
            val maxFrames = (budgetBytes / bytesPerFrame).coerceIn(1L, 120L).toInt()
            return FrameBudget(
                widgetWidthPx = widgetW,
                widgetHeightPx = widgetH,
                bytesPerFrame = bytesPerFrame,
                budgetBytes = budgetBytes,
                maxFrames = maxFrames,
                isOpaqueRgb565 = opaque,
            )
        }
    }
}
