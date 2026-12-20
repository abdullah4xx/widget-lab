package com.widget.lab.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.widget.lab.WidgetLabApp
import com.widget.lab.engine.ExpressionResolver
import com.widget.lab.engine.LayerSpec
import com.widget.lab.engine.WidgetRuntimeData
import com.widget.lab.engine.WidgetSpec
import com.widget.lab.ui.design.colors.ObsidianColors
import com.widget.lab.ui.design.components.ObsidianProgressIndicator
import com.widget.lab.ui.design.motion.ObsidianMotion
import com.widget.lab.ui.design.shapes.ObsidianShapes
import com.widget.lab.ui.design.spacing.ObsidianSpacing
import com.widget.lab.ui.design.typography.ObsidianTypography
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

enum class WallpaperBackdrop(val labelAr: String) {
    GRID("شبكة"),
    DARK("داكن"),
    SLATE("رمادي"),
    LIGHT("فاتح"),
}

/**
 * Architectural matte preview container used in Studio, Editor, and Import screens.
 */
@Composable
fun WallpaperPreviewStage(
    spec: WidgetSpec,
    overrides: Map<String, Any>,
    runtimeData: WidgetRuntimeData,
    maxFrames: Int,
    backdrop: WallpaperBackdrop,
    onBackdropChange: (WallpaperBackdrop) -> Unit,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true,
    manualFrameIndex: Int? = null,
    showBackdropSelector: Boolean = true,
    maxRenderWidthPx: Int = 760,
    compactPadding: Boolean = false,
) {
    val stageBg by animateColorAsState(
        targetValue = when (backdrop) {
            WallpaperBackdrop.GRID -> ObsidianColors.PrimarySurface
            WallpaperBackdrop.DARK -> ObsidianColors.MainBackground
            WallpaperBackdrop.SLATE -> ObsidianColors.SecondarySurface
            WallpaperBackdrop.LIGHT -> Color(0xFFE7EAE8)
        },
        animationSpec = ObsidianMotion.stateSpec(),
        label = "stage_bg",
    )
    val isLightStage = backdrop == WallpaperBackdrop.LIGHT
    val chromeBg = if (isLightStage) Color.Black.copy(alpha = 0.08f) else ObsidianColors.MainBackground.copy(alpha = 0.72f)
    val chromeFg = if (isLightStage) Color(0xFF141617) else ObsidianColors.PrimaryText
    val chromeMuted = if (isLightStage) Color(0xFF565D5A) else ObsidianColors.MutedText
    val dotActive = if (isLightStage) Color(0xFF141617) else ObsidianColors.Accent
    val borderStroke = if (isLightStage) Color(0xFFD0D5D2) else ObsidianColors.Divider

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ObsidianShapes.previewContainer,
        color = stageBg,
        border = BorderStroke(1.dp, borderStroke),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(stageBg)
                .padding(if (compactPadding) ObsidianSpacing.sm else ObsidianSpacing.md),
        ) {
            // Architectural backdrop pattern for accurate transparency inspection
            Canvas(modifier = Modifier.matchParentSize()) {
                when (backdrop) {
                    WallpaperBackdrop.GRID -> {
                        val cell = 16.dp.toPx()
                        val altColor = ObsidianColors.SecondarySurface
                        var x = 0f
                        var row = 0
                        while (x < size.width) {
                            var y = 0f
                            var col = 0
                            while (y < size.height) {
                                if ((row + col) % 2 == 0) {
                                    drawRect(
                                        color = altColor,
                                        topLeft = Offset(x, y),
                                        size = Size(cell, cell),
                                    )
                                }
                                y += cell; col++
                            }
                            x += cell; row++
                        }
                    }
                    WallpaperBackdrop.DARK, WallpaperBackdrop.SLATE, WallpaperBackdrop.LIGHT -> {
                        val dotColor = if (isLightStage) {
                            Color.Black.copy(alpha = 0.08f)
                        } else {
                            Color.White.copy(alpha = 0.06f)
                        }
                        val step = 18.dp.toPx()
                        var x = 10.dp.toPx()
                        while (x < size.width) {
                            var y = 10.dp.toPx()
                            while (y < size.height) {
                                drawCircle(color = dotColor, radius = 1.dp.toPx(), center = Offset(x, y))
                                y += step
                            }
                            x += step
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
            ) {
                if (showBackdropSelector) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = ObsidianShapes.chip,
                            color = chromeBg,
                            border = BorderStroke(1.dp, borderStroke),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = ObsidianSpacing.xs, vertical = ObsidianSpacing.xxs),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (isPlaying) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(dotActive),
                                    )
                                }
                                Text(
                                    text = "${spec.size.cols}×${spec.size.rows} · ${spec.animation.fps}fps",
                                    style = ObsidianTypography.monoMetric,
                                    color = chromeFg,
                                )
                            }
                        }

                        Surface(
                            shape = ObsidianShapes.chip,
                            color = chromeBg,
                            border = BorderStroke(1.dp, borderStroke),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                WallpaperBackdrop.entries.forEach { mode ->
                                    val selected = mode == backdrop
                                    val pillBg by animateColorAsState(
                                        targetValue = if (selected) {
                                            if (isLightStage) Color.White else ObsidianColors.ElevatedSurface
                                        } else {
                                            Color.Transparent
                                        },
                                        animationSpec = ObsidianMotion.stateSpec(),
                                        label = "wp_pill",
                                    )
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(ObsidianShapes.chip)
                                            .clickable { onBackdropChange(mode) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Surface(
                                            shape = ObsidianShapes.chip,
                                            color = pillBg,
                                        ) {
                                            Text(
                                                text = mode.labelAr,
                                                style = ObsidianTypography.micro,
                                                color = if (selected) {
                                                    if (isLightStage) chromeFg else ObsidianColors.Accent
                                                } else chromeMuted,
                                                modifier = Modifier.padding(horizontal = ObsidianSpacing.xs, vertical = ObsidianSpacing.xxs),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                val previewMod = if (spec.size.cols <= 2) {
                    Modifier.widthIn(max = 220.dp)
                } else {
                    Modifier.fillMaxWidth()
                }
                WidgetPreviewSurface(
                    spec = spec,
                    overrides = overrides,
                    runtimeData = runtimeData,
                    maxFrames = maxFrames,
                    isPlaying = isPlaying,
                    manualFrameIndex = manualFrameIndex,
                    maxRenderWidthPx = maxRenderWidthPx,
                    isLightStage = isLightStage,
                    modifier = previewMod,
                )
            }
        }
    }
}

/**
 * Lightweight single-frame or animated thumbnail preview for Studio library grid cards.
 */
@Composable
fun WidgetThumbnailPreview(
    spec: WidgetSpec,
    overrides: Map<String, Any>,
    runtimeData: WidgetRuntimeData,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val app = remember(context) { context.applicationContext as WidgetLabApp }
    val renderer = remember(app) { app.createRenderer() }

    val ratio = (spec.canvas.w / spec.canvas.h.coerceAtLeast(1f)).coerceIn(0.65f, 3.0f)
    val renderW = 420
    val renderH = (renderW / ratio).toInt().coerceIn(110, 360)

    var bitmap by remember(spec, overrides, runtimeData) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(spec, overrides, runtimeData) {
        bitmap = withContext(Dispatchers.Default) {
            renderer.renderFrameAtProgress(spec, overrides, runtimeData, renderW, renderH, 0.25f)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(ratio)
            .clip(ObsidianShapes.card)
            .background(ObsidianColors.MainBackground)
            .padding(ObsidianSpacing.xs),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val cell = 12.dp.toPx()
            var x = 0f
            var row = 0
            while (x < size.width) {
                var y = 0f
                var col = 0
                while (y < size.height) {
                    if ((row + col) % 2 == 0) {
                        drawRect(
                            color = ObsidianColors.PrimarySurface,
                            topLeft = Offset(x, y),
                            size = Size(cell, cell),
                        )
                    }
                    y += cell; col++
                }
                x += cell; row++
            }
        }

        val currentBmp = bitmap
        if (currentBmp != null && !currentBmp.isRecycled) {
            Image(
                bitmap = currentBmp.asImageBitmap(),
                contentDescription = spec.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        } else {
            ObsidianProgressIndicator(circular = true)
        }
    }
}

/**
 * Tear-free pre-buffered animated widget preview rendered directly by WidgetRenderer.
 */
@Composable
fun WidgetPreviewSurface(
    spec: WidgetSpec,
    overrides: Map<String, Any>,
    runtimeData: WidgetRuntimeData,
    maxFrames: Int,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true,
    manualFrameIndex: Int? = null,
    maxRenderWidthPx: Int = 760,
    isLightStage: Boolean = false,
) {
    val context = LocalContext.current
    val app = remember(context) { context.applicationContext as WidgetLabApp }
    val renderer = remember(app) { app.createRenderer() }

    val ratio = (spec.canvas.w / spec.canvas.h.coerceAtLeast(1f)).coerceIn(0.6f, 3.2f)
    val renderW = maxRenderWidthPx.coerceIn(240, 960)
    val renderH = (renderW / ratio).toInt().coerceIn(120, 640)

    val hasSnake = remember(spec) { spec.layers.any { it is LayerSpec.Snake } }
    val effectiveFps = spec.animation.fps.coerceIn(1, 16)
    val totalFrames = remember(spec, maxFrames, effectiveFps) {
        ExpressionResolver.computeFrameCount(spec, maxFrames.coerceIn(1, 48), effectiveFps)
    }

    var currentFrame by remember(spec) { mutableIntStateOf(0) }
    var continuousProgress by remember(spec) { mutableFloatStateOf(0f) }
    var liveBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var bufferedFrames by remember { mutableStateOf<List<Bitmap>>(emptyList()) }

    val displayIndex = (manualFrameIndex ?: currentFrame).coerceIn(0, (totalFrames - 1).coerceAtLeast(0))

    LaunchedEffect(hasSnake, isPlaying, manualFrameIndex, spec, overrides, runtimeData, renderW, renderH) {
        if (!hasSnake) {
            liveBitmap = null
            return@LaunchedEffect
        }
        bufferedFrames = emptyList()
        if (manualFrameIndex != null) {
            val manualProgress = if (totalFrames <= 1) 0f else (manualFrameIndex.toFloat() / totalFrames.toFloat()).coerceIn(0f, 1f)
            val bmp = withContext(Dispatchers.Default) {
                renderer.renderFrameAtProgress(spec, overrides, runtimeData, renderW, renderH, manualProgress)
            }
            liveBitmap = bmp
            return@LaunchedEffect
        }
        val durationMs = (spec.animation.duration.coerceIn(2f, 30f) * 1000f)
        val stepMs = 55L
        var lastTickMs = System.currentTimeMillis()
        while (true) {
            val bmp = withContext(Dispatchers.Default) {
                renderer.renderFrameAtProgress(spec, overrides, runtimeData, renderW, renderH, continuousProgress)
            }
            liveBitmap = bmp
            if (!isPlaying) break
            delay(stepMs)
            val now = System.currentTimeMillis()
            val dt = (now - lastTickMs).coerceIn(0L, 250L)
            lastTickMs = now
            continuousProgress = (continuousProgress + dt / durationMs) % 1f
        }
    }

    LaunchedEffect(hasSnake, isPlaying, manualFrameIndex, totalFrames, effectiveFps) {
        if (!hasSnake && isPlaying && manualFrameIndex == null && totalFrames > 1) {
            val frameDelayMs = (1000L / effectiveFps).coerceIn(60L, 1000L)
            while (true) {
                delay(frameDelayMs)
                currentFrame = (currentFrame + 1) % totalFrames
            }
        }
    }

    LaunchedEffect(hasSnake, spec, overrides, runtimeData, totalFrames, renderW, renderH) {
        if (hasSnake) {
            bufferedFrames = emptyList()
            return@LaunchedEffect
        }
        val first = withContext(Dispatchers.Default) {
            renderer.renderFrame(spec, overrides, runtimeData, renderW, renderH, 0, totalFrames)
        }
        bufferedFrames = listOf(first)
        if (totalFrames > 1) {
            val all = withContext(Dispatchers.Default) {
                val list = ArrayList<Bitmap>(totalFrames)
                list.add(first)
                for (i in 1 until totalFrames) {
                    list.add(renderer.renderFrame(spec, overrides, runtimeData, renderW, renderH, i, totalFrames))
                }
                list
            }
            bufferedFrames = all
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            bufferedFrames = emptyList()
            liveBitmap = null
        }
    }

    val bmp = if (hasSnake) {
        liveBitmap
    } else {
        bufferedFrames.getOrNull(displayIndex) ?: bufferedFrames.firstOrNull()
    }
    val progressTarget = when {
        hasSnake && manualFrameIndex == null -> continuousProgress
        totalFrames > 1 -> (displayIndex + 1).toFloat() / totalFrames.toFloat()
        else -> 0f
    }
    val progressAnim by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(durationMillis = if (hasSnake) 70 else 120),
        label = "frame_progress",
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ratio)
                .let { base ->
                    if (hasSnake && manualFrameIndex == null) {
                        base.clickable { continuousProgress = 0f }
                    } else base
                },
            contentAlignment = Alignment.Center,
        ) {
            if (bmp != null && !bmp.isRecycled) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = spec.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                )
            } else {
                ObsidianProgressIndicator(circular = true)
            }
        }

        if (totalFrames > 1 || hasSnake) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.32f)
                    .height(3.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .background(if (isLightStage) Color.Black.copy(alpha = 0.14f) else ObsidianColors.InteractiveSurface),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressAnim)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(if (isLightStage) Color(0xFF141617) else ObsidianColors.Accent),
                )
            }
        }
    }
}
