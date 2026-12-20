package com.widget.lab.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.DataUsage
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.SettingsEthernet
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.widget.lab.data.ImportedWidget
import com.widget.lab.engine.ExpressionResolver
import com.widget.lab.engine.FrameBudget
import com.widget.lab.engine.ParamDefinition
import com.widget.lab.engine.ParamType
import com.widget.lab.ui.MainUiState
import com.widget.lab.ui.components.ObsidianColorPicker
import com.widget.lab.ui.components.WallpaperBackdrop
import com.widget.lab.ui.components.WallpaperPreviewStage
import com.widget.lab.ui.design.colors.ObsidianColors
import com.widget.lab.ui.design.components.BadgeTone
import com.widget.lab.ui.design.components.ObsidianCollapsibleSection
import com.widget.lab.ui.design.components.ObsidianEmptyState
import com.widget.lab.ui.design.components.ObsidianFilterChip
import com.widget.lab.ui.design.components.ObsidianIconButton
import com.widget.lab.ui.design.components.ObsidianPrimaryButton
import com.widget.lab.ui.design.components.ObsidianSecondaryButton
import com.widget.lab.ui.design.components.ObsidianSlider
import com.widget.lab.ui.design.components.ObsidianStatusBadge
import com.widget.lab.ui.design.components.ObsidianTextField
import com.widget.lab.ui.design.components.ObsidianToggle
import com.widget.lab.ui.design.shapes.ObsidianShapes
import com.widget.lab.ui.design.spacing.ObsidianSpacing
import com.widget.lab.ui.design.typography.ObsidianTypography
import java.util.Locale
import kotlin.math.roundToInt

private enum class ParamGroup(
    val title: String,
    val icon: ImageVector,
) {
    COLORS("الألوان", Icons.Outlined.Palette),
    APPEARANCE("المظهر والشفافية", Icons.Outlined.Tune),
    DIMENSIONS("الأبعاد والتخطيط", Icons.Outlined.AspectRatio),
    TYPOGRAPHY("النصوص والخطوط", Icons.Outlined.TextFields),
    EFFECTS("الحركة والتأثيرات", Icons.Outlined.Animation),
    DATA("مصادر البيانات", Icons.Outlined.DataUsage),
    ADVANCED("إعدادات متقدمة", Icons.Outlined.SettingsEthernet),
}

private fun classifyParam(param: ParamDefinition): ParamGroup {
    val k = "${param.key} ${param.label}".lowercase(Locale.US)
    return when {
        param.type == ParamType.COLOR -> ParamGroup.COLORS
        k.contains("font") || k.contains("text") || k.contains("title") || k.contains("label") || param.type == ParamType.TEXT ->
            ParamGroup.TYPOGRAPHY
        k.contains("radius") || k.contains("size") || k.contains("width") || k.contains("height") ||
            k.contains("pad") || k.contains("gap") || k.contains("stroke") || k.contains("scale") ->
            ParamGroup.DIMENSIONS
        k.contains("speed") || k.contains("fps") || k.contains("glow") || k.contains("blur") ||
            k.contains("anim") || k.contains("snake") || k.contains("pulse") ->
            ParamGroup.EFFECTS
        k.contains("github") || k.contains("streak") || k.contains("battery") || k.contains("time") ||
            k.contains("show_") || k.contains("date") ->
            ParamGroup.DATA
        k.contains("alpha") || k.contains("opacity") || k.contains("bg") || k.contains("style") ||
            k.contains("theme") || k.contains("border") ->
            ParamGroup.APPEARANCE
        param.type == ParamType.BOOL || param.type == ParamType.CHOICE -> ParamGroup.APPEARANCE
        else -> ParamGroup.ADVANCED
    }
}

@Composable
fun EditorScreen(
    widget: ImportedWidget,
    state: MainUiState,
    onBack: () -> Unit,
    onSave: (Map<String, Any>) -> Unit,
    onExport: (ImportedWidget) -> Unit,
    onPinToHome: (ImportedWidget) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val draftOverrides = remember(widget.id, widget.overrides) {
        mutableStateMapOf<String, Any>().apply { putAll(widget.overrides) }
    }
    var isPlaying by remember { mutableStateOf(true) }
    var scrubFrame by remember { mutableIntStateOf(0) }
    var backdrop by remember { mutableStateOf(WallpaperBackdrop.GRID) }
    var menuExpanded by remember { mutableStateOf(false) }

    val hasUnsavedChanges by remember(widget.overrides) {
        derivedStateOf { draftOverrides.toMap() != widget.overrides }
    }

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

    val groupedParams = remember(widget.spec.params) {
        widget.spec.params.values
            .groupBy { classifyParam(it) }
            .toSortedMap(compareBy { it.ordinal })
    }
    val expandedGroups = remember(widget.id) {
        mutableStateMapOf<ParamGroup, Boolean>().apply {
            groupedParams.keys.forEachIndexed { idx, group ->
                put(group, idx < 2)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 820.dp)
            .background(ObsidianColors.MainBackground),
    ) {
        // 1. Fixed Structured Studio Header
        Surface(
            color = ObsidianColors.PrimarySurface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ObsidianSpacing.xs, vertical = ObsidianSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
                ) {
                    ObsidianIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع للاستوديو",
                        onClick = onBack,
                        modifier = Modifier.testTag("editor_back_button"),
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = widget.displayName,
                            style = ObsidianTypography.titleCompact.copy(fontWeight = FontWeight.SemiBold),
                            color = ObsidianColors.PrimaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
                        ) {
                            ObsidianStatusBadge(
                                text = if (hasUnsavedChanges) "تعديلات غير محفوظة" else "محفوظ",
                                tone = if (hasUnsavedChanges) BadgeTone.WARNING else BadgeTone.SUCCESS,
                            )
                            Text(
                                text = "${widget.meta.cols}×${widget.meta.rows} · ${widget.meta.paramCount} خاصية",
                                style = ObsidianTypography.micro,
                                color = ObsidianColors.MutedText,
                            )
                        }
                    }

                    Box {
                        ObsidianIconButton(
                            icon = Icons.Filled.MoreVert,
                            contentDescription = "إجراءات إضافية",
                            onClick = { menuExpanded = true },
                            contained = true,
                            modifier = Modifier.testTag("editor_overflow_menu_button"),
                        )
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            modifier = Modifier.background(ObsidianColors.ElevatedSurface),
                        ) {
                            DropdownMenuItem(
                                text = { Text("تثبيت للشاشة الرئيسية", style = ObsidianTypography.body, color = ObsidianColors.PrimaryText) },
                                leadingIcon = { Icon(Icons.Filled.PushPin, null, tint = ObsidianColors.Accent) },
                                onClick = {
                                    menuExpanded = false
                                    onPinToHome(widget.copy(overrides = draftOverrides.toMap()))
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("تصدير الملف المعدل", style = ObsidianTypography.body, color = ObsidianColors.PrimaryText) },
                                leadingIcon = { Icon(Icons.Outlined.FileUpload, null, tint = ObsidianColors.SecondaryText) },
                                onClick = {
                                    menuExpanded = false
                                    onExport(widget.copy(overrides = draftOverrides.toMap()))
                                },
                                modifier = Modifier.testTag("editor_export_button"),
                            )
                            DropdownMenuItem(
                                text = { Text("إعادة التعيين للافتراضي", style = ObsidianTypography.body, color = ObsidianColors.Error) },
                                leadingIcon = { Icon(Icons.Filled.RestartAlt, null, tint = ObsidianColors.Error) },
                                onClick = {
                                    menuExpanded = false
                                    draftOverrides.clear()
                                },
                                modifier = Modifier.testTag("editor_reset_button"),
                            )
                        }
                    }
                }
                HorizontalDivider(color = ObsidianColors.Divider, thickness = 1.dp)
            }
        }

        // 2 & 3. Responsive Preview + Parameter Workspace (never clips bottom save bar on compact heights)
        androidx.compose.foundation.layout.BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            val pinPreviewAboveParams = maxHeight >= 460.dp

            Column(modifier = Modifier.fillMaxSize()) {
                if (pinPreviewAboveParams) {
                    EditorLivePreviewSection(
                        widget = widget,
                        draftOverrides = draftOverrides,
                        state = state,
                        totalFrames = totalFrames,
                        backdrop = backdrop,
                        onBackdropChange = { backdrop = it },
                        isPlaying = isPlaying,
                        onTogglePlay = { isPlaying = !isPlaying },
                        scrubFrame = scrubFrame,
                        onScrub = {
                            isPlaying = false
                            scrubFrame = it
                        },
                        budgetBytesPerFrame = budget?.bytesPerFrame,
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("editor_list"),
                    contentPadding = PaddingValues(
                        start = ObsidianSpacing.md,
                        end = ObsidianSpacing.md,
                        top = ObsidianSpacing.xxs,
                        bottom = ObsidianSpacing.lg,
                    ),
                    verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                ) {
                    if (!pinPreviewAboveParams) {
                        item {
                            EditorLivePreviewSection(
                                widget = widget,
                                draftOverrides = draftOverrides,
                                state = state,
                                totalFrames = totalFrames,
                                backdrop = backdrop,
                                onBackdropChange = { backdrop = it },
                                isPlaying = isPlaying,
                                onTogglePlay = { isPlaying = !isPlaying },
                                scrubFrame = scrubFrame,
                                onScrub = {
                                    isPlaying = false
                                    scrubFrame = it
                                },
                                budgetBytesPerFrame = budget?.bytesPerFrame,
                                horizontalPadding = false,
                            )
                        }
                    }

                    if (groupedParams.isEmpty()) {
                        item {
                            ObsidianEmptyState(
                                icon = Icons.Outlined.Tune,
                                title = "لا توجد خصائص قابلة للتعديل",
                                description = "هذا القالب يستخدم قيماً ثابتة ولا يحتوي على متغيرات (params) مخصصة.",
                            )
                        }
                    } else {
                        items(groupedParams.entries.toList(), key = { it.key.name }) { (group, params) ->
                            val expanded = expandedGroups[group] ?: true
                            ObsidianCollapsibleSection(
                                title = group.title,
                                leadingIcon = group.icon,
                                badgeText = "${params.size}",
                                expanded = expanded,
                                onToggle = { expandedGroups[group] = !expanded },
                            ) {
                                params.forEachIndexed { index, param ->
                                    if (index > 0) {
                                        HorizontalDivider(color = ObsidianColors.Divider, thickness = 1.dp)
                                    }
                                    ParamEditorRow(
                                        param = param,
                                        currentValue = draftOverrides[param.key] ?: param.defaultRaw,
                                        onValueChange = { newVal -> draftOverrides[param.key] = newVal },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Bottom Action Bar (Cancel + Save & Apply)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding(),
            color = ObsidianColors.PrimarySurface,
            border = BorderStroke(1.dp, ObsidianColors.Divider),
            shape = ObsidianShapes.bottomSheet,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ObsidianSpacing.md, vertical = ObsidianSpacing.sm),
                horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
            ) {
                ObsidianSecondaryButton(
                    text = "إلغاء",
                    onClick = onBack,
                    modifier = Modifier.weight(0.36f),
                )
                ObsidianPrimaryButton(
                    text = "حفظ وتطبيق",
                    leadingIcon = Icons.Filled.Save,
                    onClick = { onSave(draftOverrides.toMap()) },
                    modifier = Modifier
                        .weight(0.64f)
                        .testTag("editor_save_button"),
                )
            }
        }
    }
}

@Composable
private fun EditorLivePreviewSection(
    widget: ImportedWidget,
    draftOverrides: Map<String, Any>,
    state: MainUiState,
    totalFrames: Int,
    backdrop: WallpaperBackdrop,
    onBackdropChange: (WallpaperBackdrop) -> Unit,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    scrubFrame: Int,
    onScrub: (Int) -> Unit,
    budgetBytesPerFrame: Long?,
    horizontalPadding: Boolean = true,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (horizontalPadding) Modifier.padding(horizontal = ObsidianSpacing.md, vertical = ObsidianSpacing.sm)
                else Modifier.padding(vertical = ObsidianSpacing.xs),
            ),
        verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
    ) {
        WallpaperPreviewStage(
            spec = widget.spec,
            overrides = draftOverrides.toMap(),
            runtimeData = state.runtimeData,
            maxFrames = totalFrames,
            backdrop = backdrop,
            onBackdropChange = onBackdropChange,
            isPlaying = isPlaying,
            manualFrameIndex = if (isPlaying) null else scrubFrame,
            compactPadding = true,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
        ) {
            ObsidianIconButton(
                icon = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (isPlaying) "إيقاف المعاينة" else "تشغيل المعاينة",
                onClick = onTogglePlay,
                contained = true,
                selected = isPlaying,
                modifier = Modifier.testTag("editor_play_pause_button"),
            )
            if (totalFrames > 1) {
                ObsidianSlider(
                    value = scrubFrame.toFloat(),
                    onValueChange = { onScrub(it.roundToInt().coerceIn(0, totalFrames - 1)) },
                    valueRange = 0f..(totalFrames - 1).toFloat(),
                    modifier = Modifier.weight(1f),
                )
                ObsidianStatusBadge(
                    text = "${scrubFrame + 1}/$totalFrames",
                    monospace = true,
                )
            } else {
                Spacer(Modifier.weight(1f))
            }
            budgetBytesPerFrame?.let { bytes ->
                ObsidianStatusBadge(
                    text = "${bytes / 1024}KB/إطار",
                    monospace = true,
                )
            }
        }
    }
}

@Composable
private fun ParamEditorRow(
    param: ParamDefinition,
    currentValue: Any,
    onValueChange: (Any) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = ObsidianSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = param.label,
                    style = ObsidianTypography.bodyMedium,
                    color = ObsidianColors.PrimaryText,
                )
                Text(
                    text = param.key,
                    style = ObsidianTypography.micro.copy(fontFamily = ObsidianTypography.code.fontFamily),
                    color = ObsidianColors.MutedText,
                )
            }

            if (param.type == ParamType.NUMBER) {
                val min = (param.min ?: 0.0).toFloat()
                val max = (param.max ?: 100.0).toFloat()
                val step = (param.step ?: 1.0).toFloat()
                val value = ((currentValue as? Number)?.toFloat() ?: min).coerceIn(min, max)
                val formatted = when {
                    min == 0f && max == 1f -> "${(value * 100).roundToInt()}%"
                    step >= 1f -> value.roundToInt().toString()
                    else -> String.format(Locale.US, "%.2f", value)
                }
                ObsidianStatusBadge(
                    text = formatted,
                    tone = BadgeTone.ACCENT,
                    monospace = true,
                )
            }
        }

        when (param.type) {
            ParamType.COLOR -> {
                ObsidianColorPicker(
                    hex = currentValue.toString(),
                    onHexChange = onValueChange,
                )
            }

            ParamType.NUMBER -> {
                val min = (param.min ?: 0.0).toFloat()
                val max = (param.max ?: 100.0).toFloat()
                val step = (param.step ?: 1.0).toFloat().coerceAtLeast(0.01f)
                val value = ((currentValue as? Number)?.toFloat() ?: min).coerceIn(min, max)
                ObsidianSlider(
                    value = value,
                    onValueChange = { raw ->
                        val snapped = ((raw / step).roundToInt() * step).coerceIn(min, max)
                        val outVal: Number = if (step >= 1f) snapped.roundToInt() else snapped
                        onValueChange(outVal)
                    },
                    valueRange = min..max,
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
                        style = ObsidianTypography.caption,
                        color = if (checked) ObsidianColors.Accent else ObsidianColors.MutedText,
                    )
                    ObsidianToggle(
                        checked = checked,
                        onCheckedChange = onValueChange,
                    )
                }
            }

            ParamType.TEXT -> {
                val text = currentValue.toString()
                val maxLen = param.maxLength ?: 60
                ObsidianTextField(
                    value = text,
                    onValueChange = { if (it.length <= maxLen) onValueChange(it) },
                    supportingText = "${text.length}/$maxLen",
                    singleLine = true,
                )
            }

            ParamType.CHOICE -> {
                val selected = currentValue.toString()
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
                ) {
                    items(param.options) { opt ->
                        ObsidianFilterChip(
                            label = opt,
                            selected = opt == selected,
                            onClick = { onValueChange(opt) },
                        )
                    }
                }
            }
        }
    }
}
