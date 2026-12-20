package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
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
import com.example.WidgetLabApp
import com.example.engine.ExpressionResolver
import com.example.engine.LayerSpec
import com.example.engine.WidgetRuntimeData
import com.example.engine.WidgetSpec
import com.example.ui.theme.JetBrainsMonoFamily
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
 * Clean flat matte preview stage (zero purple, zero spectrum gradients) so users can accurately
 * judge widget transparency, corner radius, and motion timing.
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
) {
    val stageBg by animateColorAsState(
        targetValue = when (backdrop) {
            WallpaperBackdrop.GRID -> Color(0xFF181818)
            WallpaperBackdrop.DARK -> Color(0xFF101010)
            WallpaperBackdrop.SLATE -> Color(0xFF2A2A2A)
            WallpaperBackdrop.LIGHT -> Color(0xFFEDEDED)
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "wp_bg",
    )
    val isLightStage = backdrop == WallpaperBackdrop.LIGHT
    val chromeBg = if (isLightStage) Color.Black.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.30f)
    val chromeFg = if (isLightStage) Color(0xFF1A1A1A) else Color(0xFFEAEAEA)
    val chromeMuted = if (isLightStage) Color(0xFF5C5C5C) else Color(0xFF9E9E9E)
    val indicatorColor = if (isLightStage) Color(0xFF1C1C1C) else Color(0xFFE8E8E8)
    val borderStroke = if (isLightStage) Color(0xFFD6D6D6) else Color(0xFF2E2E2E)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = stageBg,
        border = BorderStroke(1.dp, borderStroke),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(stageBg)
                .padding(horizontal = 14.dp, vertical = 14.dp),
        ) {
            // Crisp flat architectural pattern so transparency is immediately visible
            Canvas(modifier = Modifier.matchParentSize()) {
                when (backdrop) {
                    WallpaperBackdrop.GRID -> {
                        val cell = 16.dp.toPx()
                        val altColor = Color(0xFF222222)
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
                            Color.Black.copy(alpha = 0.09f)
                        } else {
                            Color.White.copy(alpha = 0.07f)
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (showBackdropSelector) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = chromeBg,
                            border = BorderStroke(
                                1.dp,
                                if (isLightStage) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.08f),
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (isPlaying) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(indicatorColor),
                                    )
                                }
                                Text(
                                    text = "${spec.size.cols}×${spec.size.rows} · ${spec.animation.fps}fps",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = chromeFg,
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = chromeBg,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(0.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                WallpaperBackdrop.entries.forEach { mode ->
                                    val selected = mode == backdrop
                                    val pillBg by animateColorAsState(
                                        targetValue = if (selected) {
                                            if (isLightStage) Color.White else Color.White.copy(alpha = 0.16f)
                                        } else {
                                            Color.Transparent
                                        },
                                        label = "wp_pill",
                                    )
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(CircleShape)
                                            .clickable { onBackdropChange(mode) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = pillBg,
                                        ) {
                                            Text(
                                                text = mode.labelAr,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (selected) chromeFg else chromeMuted,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                val previewMod = if (spec.size.cols <= 2) {
                    Modifier.widthIn(max = 212.dp)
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
                    maxRenderWidthPx = 760,
                    isLightStage = isLightStage,
                    modifier = previewMod,
                )
            }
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

    // Continuous ultra-smooth preview for snake widgets (single bitmap in RAM at a time)
    LaunchedEffect(hasSnake, isPlaying, manualFrameIndex, spec, overrides, runtimeData, renderW, renderH) {
        if (!hasSnake) return@LaunchedEffect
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

    // Standard buffered frame playback for non-snake widgets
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
        if (hasSnake) return@LaunchedEffect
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
        verticalArrangement = Arrangement.spacedBy(8.dp),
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
                CircularProgressIndicator(
                    color = if (isLightStage) Color(0xFF1C1C1C) else Color(0xFFE8E8E8),
                )
            }
        }

        if (totalFrames > 1 || hasSnake) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.32f)
                    .height(3.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .background(if (isLightStage) Color.Black.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.14f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressAnim)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(if (isLightStage) Color(0xFF1C1C1C) else Color(0xFFE8E8E8)),
                )
            }
        }
    }
}
