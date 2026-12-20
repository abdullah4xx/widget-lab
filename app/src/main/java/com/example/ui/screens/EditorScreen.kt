package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ImportedWidget
import com.example.engine.ColorParser
import com.example.engine.ExpressionResolver
import com.example.engine.FrameBudget
import com.example.engine.ParamDefinition
import com.example.engine.ParamType
import com.example.ui.MainUiState
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.components.WallpaperPreviewStage
import com.example.ui.theme.JetBrainsMonoFamily
import kotlin.math.roundToInt

private val PRESET_SWATCHES = listOf(
    "#121212", "#1D1E20", "#404040", "#8A8A8A", "#D4D4D4",
    "#F5F5F5", "#1D1E2099", "#00000000", "#EE4044", "#2EE555",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    widget: ImportedWidget,
    state: MainUiState,
    onBack: () -> Unit,
    onSave: (Map<String, Any>) -> Unit,
    onExport: (ImportedWidget) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val draftOverrides = remember(widget.id, widget.overrides) {
        mutableStateMapOf<String, Any>().apply { putAll(widget.overrides) }
    }
    var isPlaying by remember { mutableStateOf(true) }
    var scrubFrame by remember { mutableIntStateOf(0) }
    var backdrop by remember { mutableStateOf(WallpaperBackdrop.GRID) }
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(widget.id) { appeared = true }

    val totalFrames = remember(widget.spec, state.settings.maxFrames) {
        ExpressionResolver.computeFrameCount(widget.spec, minOf(state.settings.maxFrames + 20, 48), widget.spec.animation.fps)
    }

    val metrics = state.deviceMetrics
    val budget = remember(metrics, state.settings, widget.spec) {
        if (metrics != null) {
            FrameBudget.calculate(
                screenW = metrics.screenWidthPx,
                screenH = metrics.screenHeightPx,
                widgetW = (widget.spec.size.cols * 80 * metrics.density * state.settings.resolutionScale).toInt(),
                widgetH = (widget.spec.size.rows * 72 * metrics.density * state.settings.resolutionScale).toInt(),
                safety = state.settings.safetyFactor.toDouble(),
                opaque = widget.spec.opaque,
            )
        } else null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 700.dp),
    ) {
        CenterAlignedTopAppBar(
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = Color.Transparent,
            ),
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("editor_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                }
            },
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = widget.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "محرر المظهر والشفافية",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            actions = {
                IconButton(
                    onClick = { onExport(widget.copy(overrides = draftOverrides.toMap())) },
                    modifier = Modifier.testTag("editor_export_button"),
                ) {
                    Icon(Icons.Outlined.FileUpload, contentDescription = "تصدير الملف المعدل")
                }
                IconButton(
                    onClick = { draftOverrides.clear() },
                    modifier = Modifier.testTag("editor_reset_button"),
                ) {
                    Icon(Icons.Filled.RestartAlt, contentDescription = "إعادة الضبط للافتراضي")
                }
            },
        )

        // Wallpaper-backed Live Preview Stage
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WallpaperPreviewStage(
                spec = widget.spec,
                overrides = draftOverrides.toMap(),
                runtimeData = state.runtimeData,
                maxFrames = totalFrames,
                backdrop = backdrop,
                onBackdropChange = { backdrop = it },
                isPlaying = isPlaying,
                manualFrameIndex = if (isPlaying) null else scrubFrame,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalIconButton(
                    onClick = { isPlaying = !isPlaying },
                    modifier = Modifier.testTag("editor_play_pause_button"),
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل",
                    )
                }
                if (totalFrames > 1) {
                    Slider(
                        value = scrubFrame.toFloat(),
                        onValueChange = {
                            isPlaying = false
                            scrubFrame = it.roundToInt().coerceIn(0, totalFrames - 1)
                        },
                        valueRange = 0f..(totalFrames - 1).toFloat(),
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
                budget?.let {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = "${it.bytesPerFrame / 1024}KB/إطار",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }

        // Animated Parameter Controls
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val paramList = widget.spec.params.values.toList()
            if (paramList.isEmpty()) {
                item {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        Text(
                            text = "هذا الملف لا يحتوي على متغيرات (params) قابلة للتعديل.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(20.dp),
                        )
                    }
                }
            } else {
                items(paramList, key = { it.key }) { param ->
                    AnimatedVisibility(
                        visible = appeared,
                        enter = fadeIn() + slideInVertically(spring(stiffness = Spring.StiffnessMediumLow)) { 28 },
                    ) {
                        ParamControlCard(
                            param = param,
                            currentValue = draftOverrides[param.key] ?: param.defaultRaw,
                            onValueChange = { newVal -> draftOverrides[param.key] = newVal },
                        )
                    }
                }
            }
        }

        // M3 Bottom Save Bar with IME & NavigationBar Safe Padding
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding(),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(0.36f),
                    shape = CircleShape,
                ) {
                    Text("إلغاء", maxLines = 1)
                }
                Button(
                    onClick = { onSave(draftOverrides.toMap()) },
                    modifier = Modifier
                        .weight(0.64f)
                        .testTag("editor_save_button"),
                    shape = CircleShape,
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("حفظ وتطبيق", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun ParamControlCard(
    param: ParamDefinition,
    currentValue: Any,
    onValueChange: (Any) -> Unit,
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = param.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                if (param.type == ParamType.NUMBER) {
                    val min = (param.min ?: 0.0).toFloat()
                    val max = (param.max ?: 100.0).toFloat()
                    val step = (param.step ?: 1.0).toFloat()
                    val value = ((currentValue as? Number)?.toFloat() ?: min).coerceIn(min, max)
                    val formatted = when {
                        min == 0f && max == 1f -> "${(value * 100).roundToInt()}%"
                        step >= 1f -> value.roundToInt().toString()
                        else -> String.format("%.2f", value)
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = formatted,
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            when (param.type) {
                ParamType.COLOR -> {
                    ColorParamEditor(hex = currentValue.toString(), onHexChange = { onValueChange(it) })
                }
                ParamType.NUMBER -> {
                    val min = (param.min ?: 0.0).toFloat()
                    val max = (param.max ?: 100.0).toFloat()
                    val step = (param.step ?: 1.0).toFloat().coerceAtLeast(0.01f)
                    val value = ((currentValue as? Number)?.toFloat() ?: min).coerceIn(min, max)
                    Slider(
                        value = value,
                        onValueChange = { raw ->
                            val snapped = ((raw / step).roundToInt() * step).coerceIn(min, max)
                            val outVal: Number = if (step >= 1f) snapped.roundToInt() else snapped
                            onValueChange(outVal)
                        },
                        valueRange = min..max,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                ParamType.BOOL -> {
                    val checked = currentValue as? Boolean ?: false
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (checked) "مفعّل" else "معطّل",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Switch(checked = checked, onCheckedChange = { onValueChange(it) })
                    }
                }
                ParamType.TEXT -> {
                    val text = currentValue.toString()
                    val maxLen = param.maxLength ?: 60
                    OutlinedTextField(
                        value = text,
                        onValueChange = { if (it.length <= maxLen) onValueChange(it) },
                        singleLine = true,
                        supportingText = { Text("${text.length}/$maxLen") },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                ParamType.CHOICE -> {
                    val selected = currentValue.toString()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        param.options.forEach { opt ->
                            FilterChip(
                                selected = opt == selected,
                                onClick = { onValueChange(opt) },
                                label = { Text(opt) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorParamEditor(
    hex: String,
    onHexChange: (String) -> Unit,
) {
    val parsedColor = ColorParser.parse(hex, android.graphics.Color.WHITE)
    val alphaNorm = remember(parsedColor) { android.graphics.Color.alpha(parsedColor) / 255f }
    val hsv = remember(parsedColor) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(parsedColor, it) }
    }
    var textDraft by remember(hex) { mutableStateOf(hex) }
    var showAdvanced by remember { mutableStateOf(false) }

    fun updateFromHsvAlpha(h: Float, s: Float, v: Float, a: Float) {
        val rgb = android.graphics.Color.HSVToColor((a * 255).roundToInt().coerceIn(0, 255), floatArrayOf(h, s, v))
        val nextHex = ColorParser.toHex(rgb, includeAlpha = a < 0.995f)
        textDraft = nextHex
        onHexChange(nextHex)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Scrollable Swatches including translucent & transparent presets (48dp touch targets)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(PRESET_SWATCHES) { swatch ->
                val isSelected = swatch.equals(hex, ignoreCase = true)
                val swatchColor = ColorParser.parse(swatch)
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.15f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "swatch_scale",
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable {
                            textDraft = swatch
                            onHexChange(swatch)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size((28 * scale).dp)
                            .clip(CircleShape)
                            .background(Color(swatchColor))
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = CircleShape,
                            ),
                    )
                }
            }
        }

        // Alpha / Transparency slider always visible (#RRGGBBAA)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("الشفافية", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(46.dp))
            Slider(
                value = alphaNorm,
                onValueChange = { newAlpha ->
                    updateFromHsvAlpha(hsv[0], hsv[1], hsv[2], newAlpha)
                },
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.tertiary,
                    activeTrackColor = MaterialTheme.colorScheme.tertiary,
                ),
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${(alphaNorm * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                color = MaterialTheme.colorScheme.tertiary,
            )
        }

        // Toggle row with checkerboard preview badge + compact advanced toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { showAdvanced = !showAdvanced }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp)),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cell = 6.dp.toPx()
                    var cx = 0f
                    var row = 0
                    while (cx < size.width) {
                        var cy = 0f
                        var col = 0
                        while (cy < size.height) {
                            val light = (row + col) % 2 == 0
                            drawRect(
                                color = if (light) Color(0xFFD0D5DD) else Color(0xFF98A2B3),
                                topLeft = Offset(cx, cy),
                                size = Size(cell, cell),
                            )
                            cy += cell; col++
                        }
                        cx += cell; row++
                    }
                    drawRect(color = Color(parsedColor))
                }
            }
            Text(
                text = hex.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = if (showAdvanced) "إخفاء الضبط" else "تعديل دقيق",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Icon(
                imageVector = if (showAdvanced) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }

        AnimatedVisibility(visible = showAdvanced) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("اللون", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(46.dp))
                    Slider(
                        value = hsv[0],
                        onValueChange = { newHue ->
                            updateFromHsvAlpha(newHue, hsv[1].coerceAtLeast(0.15f), hsv[2].coerceAtLeast(0.25f), alphaNorm)
                        },
                        valueRange = 0f..360f,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("السطوع", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(46.dp))
                    Slider(
                        value = hsv[2],
                        onValueChange = { newVal ->
                            updateFromHsvAlpha(hsv[0], hsv[1], newVal, alphaNorm)
                        },
                        valueRange = 0.04f..1f,
                        modifier = Modifier.weight(1f),
                    )
                }

                OutlinedTextField(
                    value = textDraft,
                    onValueChange = { raw ->
                        textDraft = raw
                        if (ColorParser.isValid(raw)) onHexChange(raw.trim().uppercase())
                    },
                    label = { Text("كود اللون (#RRGGBB أو #RRGGBBAA)") },
                    singleLine = true,
                    isError = !ColorParser.isValid(textDraft),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
