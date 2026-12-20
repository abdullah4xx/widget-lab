package com.widget.lab.engine

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.text.TextUtils
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Deterministic CPU frame renderer implementing the Widget Lab rendering contract (Section 8.2–8.8).
 * Supports rect, ellipse, line, path, text (Arabic RTL aware), image (pack assets), grid, and snake.
 */
class WidgetRenderer(
    private val defaultTypeface: Typeface = Typeface.DEFAULT,
    private val monoTypeface: Typeface = Typeface.MONOSPACE,
) {
    private data class PreparedGridLayout(
        val originX: Float,
        val originY: Float,
        val cols: Int,
        val rows: Int,
        val cellSize: Float,
        val gap: Float,
        val radius: Float,
        val colors: List<Int>,
        val emptyColor: Int,
        val levelGrid: Array<IntArray>, // [col][row]
    )

    private val imageCache = android.util.LruCache<String, Bitmap>(24)

    /**
     * Renders a single deterministic frame [frameIndex] of [frameCount] into a Bitmap.
     * Supports RGB_565 when spec.opaque is true to halve RemoteViews memory usage (Section 6.3 / 8.8).
     */
    fun renderFrame(
        spec: WidgetSpec,
        overrides: Map<String, Any>,
        data: WidgetRuntimeData,
        widthPx: Int,
        heightPx: Int,
        frameIndex: Int,
        frameCount: Int,
    ): Bitmap {
        val progress = if (frameCount <= 1) 0f else (frameIndex.toFloat() / frameCount.toFloat()).coerceIn(0f, 1f)
        return renderFrameAtProgress(spec, overrides, data, widthPx, heightPx, progress)
    }

    /**
     * Renders a single deterministic frame at normalized [progress] (0f..1f).
     * Used for smooth continuous in-app previews without buffering dozens of bitmaps in RAM.
     */
    fun renderFrameAtProgress(
        spec: WidgetSpec,
        overrides: Map<String, Any>,
        data: WidgetRuntimeData,
        widthPx: Int,
        heightPx: Int,
        progress: Float,
    ): Bitmap {
        val safeW = widthPx.coerceIn(16, EngineLimits.MAX_CANVAS_DIM)
        val safeH = heightPx.coerceIn(16, EngineLimits.MAX_CANVAS_DIM)
        val config = if (spec.opaque) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
        val bitmap = Bitmap.createBitmap(safeW, safeH, config)
        val canvas = Canvas(bitmap)

        val safeProgress = progress.coerceIn(0f, 1f)

        // Compute canvas fit transform
        val cw = spec.canvas.w.coerceAtLeast(1f)
        val ch = spec.canvas.h.coerceAtLeast(1f)
        val scaleX: Float
        val scaleY: Float
        val offsetX: Float
        val offsetY: Float

        when (spec.fit) {
            FitMode.STRETCH -> {
                scaleX = safeW / cw
                scaleY = safeH / ch
                offsetX = 0f
                offsetY = 0f
            }
            FitMode.COVER -> {
                val s = maxOf(safeW / cw, safeH / ch)
                scaleX = s; scaleY = s
                offsetX = (safeW - cw * s) / 2f
                offsetY = (safeH - ch * s) / 2f
            }
            FitMode.CONTAIN -> {
                val s = min(safeW / cw, safeH / ch)
                scaleX = s; scaleY = s
                offsetX = (safeW - cw * s) / 2f
                offsetY = (safeH - ch * s) / 2f
            }
        }

        // Fill background
        if (spec.background != null) {
            val bgColor = ExpressionResolver.resolveColor(spec.background, spec.params, overrides, Color.TRANSPARENT)
            if (bgColor != Color.TRANSPARENT) {
                canvas.drawColor(bgColor)
            }
        } else if (spec.opaque) {
            canvas.drawColor(Color.parseColor("#0D1117"))
        }

        canvas.save()
        canvas.translate(offsetX, offsetY)
        canvas.scale(scaleX, scaleY)

        // Precompute grid layouts & eaten cell sets for snakes targeting grids
        val gridLayouts = HashMap<String, PreparedGridLayout>()
        val eatenByGrid = HashMap<String, MutableSet<SnakeEngine.GridCellCoord>>()

        for (layer in spec.layers) {
            if (layer is LayerSpec.Grid) {
                val layout = prepareGridLayout(layer, spec.params, overrides, data)
                if (!layer.common.id.isNullOrBlank()) {
                    gridLayouts[layer.common.id] = layout
                }
            }
        }

        // Evaluate snakes first so target grids show cells eaten at this frame
        val snakeStates = HashMap<LayerSpec.Snake, SnakeEngine.SnakeFrameState>()
        for (layer in spec.layers) {
            if (layer is LayerSpec.Snake) {
                val targetGrid = gridLayouts[layer.eats] ?: continue
                val segs = ExpressionResolver.resolveNumber(layer.segments, spec.params, overrides, 4f).toInt().coerceIn(1, 12)
                val speed = ExpressionResolver.resolveNumber(layer.speed, spec.params, overrides, 1f).coerceIn(0.1f, 8f)
                val state = SnakeEngine.evaluate(
                    cols = targetGrid.cols,
                    rows = targetGrid.rows,
                    segmentCount = segs,
                    progress = safeProgress,
                    speed = speed,
                )
                snakeStates[layer] = state
                eatenByGrid.getOrPut(layer.eats) { HashSet() }.addAll(state.eatenSet)
            }
        }

        // Draw layers bottom-to-top
        for (layer in spec.layers) {
            drawLayer(
                canvas = canvas,
                layer = layer,
                spec = spec,
                overrides = overrides,
                data = data,
                progress = safeProgress,
                gridLayouts = gridLayouts,
                eatenByGrid = eatenByGrid,
                snakeStates = snakeStates,
            )
        }

        canvas.restore()
        return bitmap
    }

    private fun prepareGridLayout(
        layer: LayerSpec.Grid,
        params: Map<String, ParamDefinition>,
        overrides: Map<String, Any>,
        data: WidgetRuntimeData,
    ): PreparedGridLayout {
        val cols = ExpressionResolver.resolveNumber(layer.weeks, params, overrides, 14f).toInt().coerceIn(1, 54)
        val rows = 7
        val cellSize = ExpressionResolver.resolveNumber(layer.cell.size, params, overrides, 12f).coerceAtLeast(2f)
        val gap = ExpressionResolver.resolveNumber(layer.cell.gap, params, overrides, 3f).coerceAtLeast(0f)
        val radius = ExpressionResolver.resolveNumber(layer.cell.radius, params, overrides, 2.5f).coerceAtLeast(0f)
        val x = ExpressionResolver.resolveNumber(layer.common.x, params, overrides, 0f)
        val y = ExpressionResolver.resolveNumber(layer.common.y, params, overrides, 0f)

        val defaultPalette = listOf("#161B22", "#0E4429", "#006D32", "#26A641", "#39D353")
        val resolvedColors = (0..4).map { idx ->
            val raw = layer.colors.getOrNull(idx) ?: defaultPalette[idx]
            ExpressionResolver.resolveColor(raw, params, overrides, ColorParser.parse(defaultPalette[idx]))
        }
        val emptyColor = layer.emptyColor?.let {
            ExpressionResolver.resolveColor(it, params, overrides, resolvedColors[0])
        } ?: resolvedColors[0]

        val sourceDays = data.github?.days ?: emptyList()
        val totalCells = cols * rows
        val tailDays = if (sourceDays.size >= totalCells) {
            sourceDays.takeLast(totalCells)
        } else {
            // Pad missing leading days with empty cells so layout stays exact
            List(totalCells - sourceDays.size) { ContributionDay("", 0, 0) } + sourceDays
        }

        val grid = Array(cols) { IntArray(rows) }
        for (idx in 0 until totalCells) {
            val col = idx / rows
            val row = idx % rows
            grid[col][row] = tailDays[idx].level.coerceIn(0, 4)
        }

        return PreparedGridLayout(
            originX = x,
            originY = y,
            cols = cols,
            rows = rows,
            cellSize = cellSize,
            gap = gap,
            radius = radius,
            colors = resolvedColors,
            emptyColor = emptyColor,
            levelGrid = grid,
        )
    }

    private fun drawLayer(
        canvas: Canvas,
        layer: LayerSpec,
        spec: WidgetSpec,
        overrides: Map<String, Any>,
        data: WidgetRuntimeData,
        progress: Float,
        gridLayouts: Map<String, PreparedGridLayout>,
        eatenByGrid: Map<String, MutableSet<SnakeEngine.GridCellCoord>>,
        snakeStates: Map<LayerSpec.Snake, SnakeEngine.SnakeFrameState>,
    ) {
        val c = layer.common
        var opacity = ExpressionResolver.resolveNumber(c.opacity, spec.params, overrides, 1f)
        var x = ExpressionResolver.resolveNumber(c.x, spec.params, overrides, 0f)
        var y = ExpressionResolver.resolveNumber(c.y, spec.params, overrides, 0f)
        var scale = ExpressionResolver.resolveNumber(c.scale, spec.params, overrides, 1f)
        var rotation = ExpressionResolver.resolveNumber(c.rotation, spec.params, overrides, 0f)
        var animatedColor: Int? = null

        for (anim in c.anim) {
            when (anim.prop) {
                "opacity" -> opacity = TimelineEvaluator.evaluateNumber(anim, progress, spec.params, overrides, opacity)
                "x" -> x = TimelineEvaluator.evaluateNumber(anim, progress, spec.params, overrides, x)
                "y" -> y = TimelineEvaluator.evaluateNumber(anim, progress, spec.params, overrides, y)
                "scale" -> scale = TimelineEvaluator.evaluateNumber(anim, progress, spec.params, overrides, scale)
                "rotation" -> rotation = TimelineEvaluator.evaluateNumber(anim, progress, spec.params, overrides, rotation)
                "color" -> animatedColor = TimelineEvaluator.evaluateColor(anim, progress, spec.params, overrides, Color.WHITE)
            }
        }

        opacity = opacity.coerceIn(0f, 1f)
        if (opacity <= 0.005f) return

        canvas.save()
        c.clip?.let { clip ->
            if (clip.w > 0f && clip.h > 0f) {
                val clipPath = Path().apply {
                    addRoundRect(RectF(clip.x, clip.y, clip.x + clip.w, clip.y + clip.h), clip.radius.coerceAtLeast(0f), clip.radius.coerceAtLeast(0f), Path.Direction.CW)
                }
                canvas.clipPath(clipPath)
            }
        }

        // Grids and snakes manage their own origin coordinate directly
        if (layer !is LayerSpec.Grid && layer !is LayerSpec.Snake) {
            canvas.translate(x, y)
            if (rotation != 0f || scale != 1f) {
                val (px, py) = when (layer) {
                    is LayerSpec.Rect -> {
                        val w = ExpressionResolver.resolveNumber(layer.w, spec.params, overrides, 0f)
                        val h = ExpressionResolver.resolveNumber(layer.h, spec.params, overrides, 0f)
                        (w * 0.5f) to (h * 0.5f)
                    }
                    is LayerSpec.Ellipse -> {
                        val w = ExpressionResolver.resolveNumber(layer.w, spec.params, overrides, 0f)
                        val h = ExpressionResolver.resolveNumber(layer.h, spec.params, overrides, 0f)
                        (w * 0.5f) to (h * 0.5f)
                    }
                    is LayerSpec.Image -> {
                        val w = ExpressionResolver.resolveNumber(layer.w, spec.params, overrides, 0f)
                        val h = ExpressionResolver.resolveNumber(layer.h, spec.params, overrides, 0f)
                        (w * 0.5f) to (h * 0.5f)
                    }
                    is LayerSpec.Line -> {
                        val x2 = ExpressionResolver.resolveNumber(layer.x2, spec.params, overrides, 0f)
                        val y2 = ExpressionResolver.resolveNumber(layer.y2, spec.params, overrides, 0f)
                        (x2 * 0.5f) to (y2 * 0.5f)
                    }
                    is LayerSpec.Path -> {
                        val bounds = RectF()
                        SvgPathParser.parse(layer.d).computeBounds(bounds, true)
                        bounds.centerX() to bounds.centerY()
                    }
                    else -> 0f to 0f
                }
                if (rotation != 0f) canvas.rotate(rotation, px, py)
                if (scale != 1f) canvas.scale(scale, scale, px, py)
            }
        }

        when (layer) {
            is LayerSpec.Rect -> drawRect(canvas, layer, spec, overrides, opacity, animatedColor)
            is LayerSpec.Ellipse -> drawEllipse(canvas, layer, spec, overrides, opacity, animatedColor)
            is LayerSpec.Line -> drawLine(canvas, layer, spec, overrides, opacity, animatedColor)
            is LayerSpec.Path -> drawPath(canvas, layer, spec, overrides, opacity, animatedColor)
            is LayerSpec.Text -> drawText(canvas, layer, spec, overrides, data, opacity, animatedColor)
            is LayerSpec.Image -> drawImage(canvas, layer, spec, overrides, data, opacity)
            is LayerSpec.Grid -> {
                val layout = layer.common.id?.let { gridLayouts[it] } ?: prepareGridLayout(layer, spec.params, overrides, data)
                val eaten = layer.common.id?.let { eatenByGrid[it] } ?: emptySet()
                drawGrid(canvas, layout, eaten, opacity)
            }
            is LayerSpec.Snake -> {
                val targetGrid = gridLayouts[layer.eats]
                val state = snakeStates[layer]
                if (targetGrid != null && state != null) {
                    drawSnake(canvas, layer, targetGrid, state, spec, overrides, opacity, animatedColor)
                }
            }
        }

        canvas.restore()
    }

    private fun drawRect(
        canvas: Canvas,
        layer: LayerSpec.Rect,
        spec: WidgetSpec,
        overrides: Map<String, Any>,
        opacity: Float,
        animatedColor: Int?,
    ) {
        val w = ExpressionResolver.resolveNumber(layer.w, spec.params, overrides, 0f)
        val h = ExpressionResolver.resolveNumber(layer.h, spec.params, overrides, 0f)
        val r = ExpressionResolver.resolveNumber(layer.radius, spec.params, overrides, 0f)
        val rect = RectF(0f, 0f, w, h)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        if (layer.fill != null || animatedColor != null) {
            paint.style = Paint.Style.FILL
            applyFill(paint, layer.fill, animatedColor, w, h, spec.params, overrides, opacity)
            canvas.drawRoundRect(rect, r, r, paint)
        }
        val sw = ExpressionResolver.resolveNumber(layer.strokeWidth, spec.params, overrides, 0f)
        if (layer.stroke != null && sw > 0f) {
            paint.shader = null
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = sw
            paint.color = ColorParser.applyAlpha(
                ExpressionResolver.resolveColor(layer.stroke, spec.params, overrides, Color.TRANSPARENT),
                opacity,
            )
            canvas.drawRoundRect(rect, r, r, paint)
        }
    }

    private fun drawEllipse(
        canvas: Canvas,
        layer: LayerSpec.Ellipse,
        spec: WidgetSpec,
        overrides: Map<String, Any>,
        opacity: Float,
        animatedColor: Int?,
    ) {
        val w = ExpressionResolver.resolveNumber(layer.w, spec.params, overrides, 0f)
        val h = ExpressionResolver.resolveNumber(layer.h, spec.params, overrides, 0f)
        val rect = RectF(0f, 0f, w, h)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        if (layer.fill != null || animatedColor != null) {
            paint.style = Paint.Style.FILL
            applyFill(paint, layer.fill, animatedColor, w, h, spec.params, overrides, opacity)
            canvas.drawOval(rect, paint)
        }
        val sw = ExpressionResolver.resolveNumber(layer.strokeWidth, spec.params, overrides, 0f)
        if (layer.stroke != null && sw > 0f) {
            paint.shader = null
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = sw
            paint.color = ColorParser.applyAlpha(
                ExpressionResolver.resolveColor(layer.stroke, spec.params, overrides, Color.TRANSPARENT),
                opacity,
            )
            canvas.drawOval(rect, paint)
        }
    }

    private fun drawLine(
        canvas: Canvas,
        layer: LayerSpec.Line,
        spec: WidgetSpec,
        overrides: Map<String, Any>,
        opacity: Float,
        animatedColor: Int?,
    ) {
        val x2 = ExpressionResolver.resolveNumber(layer.x2, spec.params, overrides, 0f)
        val y2 = ExpressionResolver.resolveNumber(layer.y2, spec.params, overrides, 0f)
        val sw = ExpressionResolver.resolveNumber(layer.strokeWidth, spec.params, overrides, 1f)
        val color = animatedColor ?: ExpressionResolver.resolveColor(layer.stroke, spec.params, overrides, Color.WHITE)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = sw
            this.color = ColorParser.applyAlpha(color, opacity)
            strokeCap = when (layer.cap) {
                "round" -> Paint.Cap.ROUND
                "square" -> Paint.Cap.SQUARE
                else -> Paint.Cap.BUTT
            }
        }
        canvas.drawLine(0f, 0f, x2, y2, paint)
    }

    private fun drawPath(
        canvas: Canvas,
        layer: LayerSpec.Path,
        spec: WidgetSpec,
        overrides: Map<String, Any>,
        opacity: Float,
        animatedColor: Int?,
    ) {
        val path = SvgPathParser.parse(layer.d)
        val bounds = RectF()
        path.computeBounds(bounds, true)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        if (layer.fill != null || animatedColor != null) {
            paint.style = Paint.Style.FILL
            applyFill(paint, layer.fill, animatedColor, bounds.right.coerceAtLeast(1f), bounds.bottom.coerceAtLeast(1f), spec.params, overrides, opacity)
            canvas.drawPath(path, paint)
        }
        val sw = ExpressionResolver.resolveNumber(layer.strokeWidth, spec.params, overrides, 0f)
        if (layer.stroke != null && sw > 0f) {
            paint.shader = null
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = sw
            paint.strokeCap = Paint.Cap.ROUND
            paint.strokeJoin = Paint.Join.ROUND
            paint.color = ColorParser.applyAlpha(
                ExpressionResolver.resolveColor(layer.stroke, spec.params, overrides, Color.TRANSPARENT),
                opacity,
            )
            canvas.drawPath(path, paint)
        }
    }

    private fun drawText(
        canvas: Canvas,
        layer: LayerSpec.Text,
        spec: WidgetSpec,
        overrides: Map<String, Any>,
        data: WidgetRuntimeData,
        opacity: Float,
        animatedColor: Int?,
    ) {
        val rawText = ExpressionResolver.resolveText(layer.text, spec.params, overrides, data)
        var fontSize = ExpressionResolver.resolveNumber(layer.size, spec.params, overrides, 14f).coerceIn(4f, 256f)
        val baseColor = animatedColor ?: ExpressionResolver.resolveColor(layer.color, spec.params, overrides, Color.WHITE)
        val isBold = layer.weight == "bold" || layer.weight == "700" || layer.weight == "600"

        val baseType = if (layer.font == "mono") monoTypeface else defaultTypeface
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            color = ColorParser.applyAlpha(baseColor, opacity)
            typeface = if (isBold) Typeface.create(baseType, Typeface.BOLD) else baseType
        }

        val isRtl = when (layer.dir) {
            "rtl" -> true
            "ltr" -> false
            else -> TextDirectionHeuristics.FIRSTSTRONG_LTR.isRtl(rawText, 0, rawText.length)
        }

        val resolvedAlign = when (layer.align) {
            "center" -> Paint.Align.CENTER
            "right" -> Paint.Align.RIGHT
            "left" -> Paint.Align.LEFT
            "end" -> if (isRtl) Paint.Align.LEFT else Paint.Align.RIGHT
            else -> if (isRtl) Paint.Align.RIGHT else Paint.Align.LEFT
        }
        paint.textAlign = resolvedAlign

        val maxW = layer.maxWidth?.let { ExpressionResolver.resolveNumber(it, spec.params, overrides, 0f) }?.takeIf { it > 1f }
        var displayText = rawText
        var clipped = false
        if (maxW != null) {
            when (layer.overflow) {
                "shrink" -> {
                    while (paint.measureText(displayText) > maxW && fontSize > 6f) {
                        fontSize -= 0.75f
                        paint.textSize = fontSize
                    }
                }
                "ellipsis" -> {
                    displayText = TextUtils.ellipsize(rawText, paint, maxW, TextUtils.TruncateAt.END).toString()
                }
                "clip" -> {
                    val clipFm = paint.fontMetrics
                    val clipBottom = (clipFm.descent - clipFm.ascent).coerceAtLeast(fontSize) + 2f
                    val (clipLeft, clipRight) = when (resolvedAlign) {
                        Paint.Align.CENTER -> (-maxW * 0.5f) to (maxW * 0.5f)
                        Paint.Align.RIGHT -> (-maxW) to 0f
                        Paint.Align.LEFT -> 0f to maxW
                    }
                    canvas.save()
                    canvas.clipRect(clipLeft, 0f, clipRight, clipBottom)
                    clipped = true
                }
            }
        }

        val fm = paint.fontMetrics
        val baseline = -fm.ascent
        canvas.drawText(displayText, 0f, baseline, paint)

        if (clipped) {
            canvas.restore()
        }
    }

    private fun drawImage(
        canvas: Canvas,
        layer: LayerSpec.Image,
        spec: WidgetSpec,
        overrides: Map<String, Any>,
        data: WidgetRuntimeData,
        opacity: Float,
    ) {
        val bytes = data.assets[layer.src] ?: return
        val cacheKey = "${layer.src}:${bytes.size}:${bytes.contentHashCode()}"
        val bmp = imageCache.get(cacheKey) ?: run {
            val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return
            imageCache.put(cacheKey, decoded)
            decoded
        }
        val w = ExpressionResolver.resolveNumber(layer.w, spec.params, overrides, bmp.width.toFloat())
        val h = ExpressionResolver.resolveNumber(layer.h, spec.params, overrides, bmp.height.toFloat())
        if (w <= 0f || h <= 0f || bmp.width <= 0 || bmp.height <= 0) return

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            alpha = (opacity * 255).toInt().coerceIn(0, 255)
        }
        val bw = bmp.width.toFloat()
        val bh = bmp.height.toFloat()
        when (layer.fit) {
            FitMode.STRETCH -> {
                canvas.drawBitmap(bmp, null, RectF(0f, 0f, w, h), paint)
            }
            FitMode.CONTAIN -> {
                val scale = min(w / bw, h / bh)
                val dw = bw * scale
                val dh = bh * scale
                val dx = (w - dw) * 0.5f
                val dy = (h - dh) * 0.5f
                canvas.drawBitmap(bmp, null, RectF(dx, dy, dx + dw, dy + dh), paint)
            }
            FitMode.COVER -> {
                val scale = maxOf(w / bw, h / bh)
                val dw = bw * scale
                val dh = bh * scale
                val dx = (w - dw) * 0.5f
                val dy = (h - dh) * 0.5f
                canvas.save()
                canvas.clipRect(0f, 0f, w, h)
                canvas.drawBitmap(bmp, null, RectF(dx, dy, dx + dw, dy + dh), paint)
                canvas.restore()
            }
        }
    }

    private fun drawGrid(
        canvas: Canvas,
        layout: PreparedGridLayout,
        eaten: Set<SnakeEngine.GridCellCoord>,
        opacity: Float,
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val step = layout.cellSize + layout.gap
        val rect = RectF()
        for (col in 0 until layout.cols) {
            for (row in 0 until layout.rows) {
                val coord = SnakeEngine.GridCellCoord(col, row)
                val level = if (coord in eaten) 0 else layout.levelGrid[col][row]
                val color = if (level == 0) layout.emptyColor else layout.colors.getOrElse(level) { layout.colors.last() }
                paint.color = ColorParser.applyAlpha(color, opacity)
                val left = layout.originX + col * step
                val top = layout.originY + row * step
                rect.set(left, top, left + layout.cellSize, top + layout.cellSize)
                canvas.drawRoundRect(rect, layout.radius, layout.radius, paint)
            }
        }
    }

    private fun drawSnake(
        canvas: Canvas,
        layer: LayerSpec.Snake,
        grid: PreparedGridLayout,
        state: SnakeEngine.SnakeFrameState,
        spec: WidgetSpec,
        overrides: Map<String, Any>,
        opacity: Float,
        animatedColor: Int?,
    ) {
        val shrink = ExpressionResolver.resolveNumber(layer.shrink, spec.params, overrides, 0.14f).coerceIn(0f, 0.45f)
        val baseColor = animatedColor ?: ExpressionResolver.resolveColor(layer.color, spec.params, overrides, Color.parseColor("#E5484D"))
        val palette = layer.colors.map { ExpressionResolver.resolveColor(it, spec.params, overrides, baseColor) }
        val step = grid.cellSize + grid.gap
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val rect = RectF()
        val points = state.interpolatedSegments
        if (points.isEmpty()) return

        // Draw crisp flat tapered rounded segments from tail to head (distinct blocks, no stick/halo/eye)
        for (seg in points.asReversed()) {
            val segIdx = seg.segmentIndex
            val factor = (1f - segIdx * shrink).coerceIn(0.46f, 1.0f)
            val segSize = grid.cellSize * factor
            val cx = grid.originX + seg.col * step + grid.cellSize * 0.5f
            val cy = grid.originY + seg.row * step + grid.cellSize * 0.5f
            val half = segSize * 0.5f
            val segColor = when {
                palette.isNotEmpty() -> palette[segIdx.coerceIn(0, palette.lastIndex)]
                else -> baseColor
            }

            paint.color = ColorParser.applyAlpha(segColor, opacity)
            val r = (segSize * 0.34f).coerceAtLeast(grid.radius)
            rect.set(cx - half, cy - half, cx + half, cy + half)
            canvas.drawRoundRect(rect, r, r, paint)
        }
    }

    private fun applyFill(
        paint: Paint,
        fill: FillSpec?,
        animatedColor: Int?,
        w: Float,
        h: Float,
        params: Map<String, ParamDefinition>,
        overrides: Map<String, Any>,
        opacity: Float,
    ) {
        if (animatedColor != null) {
            paint.shader = null
            paint.color = ColorParser.applyAlpha(animatedColor, opacity)
            return
        }
        when (fill) {
            is FillSpec.Solid -> {
                paint.shader = null
                paint.color = ColorParser.applyAlpha(
                    ExpressionResolver.resolveColor(fill.colorRef, params, overrides, Color.TRANSPARENT),
                    opacity,
                )
            }
            is FillSpec.LinearGradient -> {
                val sorted = prepareGradientStops(fill.stops, params, overrides, opacity)
                if (sorted.first.size < 2) {
                    paint.shader = null
                    paint.color = sorted.first.firstOrNull() ?: Color.TRANSPARENT
                    return
                }
                val rad = Math.toRadians(fill.angle.toDouble())
                val dx = cos(rad).toFloat()
                val dy = sin(rad).toFloat()
                val cx = w / 2f
                val cy = h / 2f
                val half = ((w + h) / 4f).coerceAtLeast(1f)
                paint.shader = LinearGradient(cx - dx * half, cy - dy * half, cx + dx * half, cy + dy * half, sorted.first, sorted.second, Shader.TileMode.CLAMP)
            }
            is FillSpec.RadialGradient -> {
                val sorted = prepareGradientStops(fill.stops, params, overrides, opacity)
                if (sorted.first.size < 2) {
                    paint.shader = null
                    paint.color = sorted.first.firstOrNull() ?: Color.TRANSPARENT
                    return
                }
                paint.shader = RadialGradient(w / 2f, h / 2f, (maxOf(w, h) / 2f).coerceAtLeast(1f), sorted.first, sorted.second, Shader.TileMode.CLAMP)
            }
            null -> {
                paint.shader = null
                paint.color = Color.TRANSPARENT
            }
        }
    }

    private fun prepareGradientStops(
        stops: List<GradientStop>,
        params: Map<String, ParamDefinition>,
        overrides: Map<String, Any>,
        opacity: Float,
    ): Pair<IntArray, FloatArray> {
        val sorted = stops.sortedBy { it.offset.coerceIn(0f, 1f) }
        val colors = IntArray(sorted.size)
        val positions = FloatArray(sorted.size)
        var prev = 0f
        for (i in sorted.indices) {
            colors[i] = ColorParser.applyAlpha(
                ExpressionResolver.resolveColor(sorted[i].colorRef, params, overrides, Color.BLACK),
                opacity,
            )
            val pos = sorted[i].offset.coerceIn(0f, 1f).coerceAtLeast(prev)
            positions[i] = pos
            prev = pos
        }
        return colors to positions
    }
}
