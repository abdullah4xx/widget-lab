package com.widget.lab.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.widget.lab.engine.ValidationIssue
import com.widget.lab.engine.ValidationResult
import com.widget.lab.ui.MainUiState
import com.widget.lab.ui.components.WallpaperBackdrop
import com.widget.lab.ui.components.WallpaperPreviewStage
import com.widget.lab.ui.design.colors.ObsidianColors
import com.widget.lab.ui.design.components.BadgeTone
import com.widget.lab.ui.design.components.ObsidianCollapsibleSection
import com.widget.lab.ui.design.components.ObsidianEmptyState
import com.widget.lab.ui.design.components.ObsidianPrimaryButton
import com.widget.lab.ui.design.components.ObsidianSecondaryButton
import com.widget.lab.ui.design.components.ObsidianSectionHeader
import com.widget.lab.ui.design.components.ObsidianSegmentedControl
import com.widget.lab.ui.design.components.ObsidianStatusBadge
import com.widget.lab.ui.design.components.ObsidianTextField
import com.widget.lab.ui.design.motion.ObsidianMotion
import com.widget.lab.ui.design.shapes.ObsidianShapes
import com.widget.lab.ui.design.spacing.ObsidianSpacing
import com.widget.lab.ui.design.typography.ObsidianTypography

private enum class ImportSourceMode(val label: String) {
    FILE("ملف أو حزمة"),
    PASTE("لصق الكود"),
}

@Composable
fun ImportScreen(
    state: MainUiState,
    onPickFile: () -> Unit,
    onDraftChange: (String) -> Unit,
    onValidate: () -> Unit,
    onFormatJson: () -> Unit,
    onSave: () -> Unit,
    onCopyFixErrors: () -> Unit,
    onNavigateToPrompt: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboardManager.current
    var sourceMode by remember { mutableStateOf(ImportSourceMode.FILE) }
    var showRawEditor by remember { mutableStateOf(true) }
    var backdrop by remember { mutableStateOf(WallpaperBackdrop.GRID) }

    val currentStep = when {
        state.validationResult?.ok == true -> 4
        state.validationResult != null -> 3
        state.importDraftJson.isNotBlank() -> 2
        else -> 1
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 820.dp)
            .testTag("import_list"),
        contentPadding = PaddingValues(
            start = ObsidianSpacing.md,
            end = ObsidianSpacing.md,
            top = ObsidianSpacing.md,
            bottom = ObsidianSpacing.xxl,
        ),
        verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.md),
    ) {
        // 1. Header & Step Progress
        item {
            Column(verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm)) {
                ObsidianSectionHeader(
                    title = "استيراد ودجت",
                    subtitle = "أضف ملف .widget.json أو .widgetpack، أو الصق مخرجات الموديل للتحقق الفوري.",
                    badge = "خطوة $currentStep/4",
                )
                ImportStepStrip(currentStep = currentStep)
            }
        }

        // 2. Method Selector + Action Tiles
        item {
            Column(verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm)) {
                ObsidianSegmentedControl(
                    options = ImportSourceMode.entries.map { it to it.label },
                    selected = sourceMode,
                    onSelect = { sourceMode = it },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                ) {
                    ObsidianSecondaryButton(
                        text = "اختيار ملف من الجهاز",
                        leadingIcon = Icons.Filled.FolderOpen,
                        onClick = {
                            sourceMode = ImportSourceMode.FILE
                            onPickFile()
                        },
                        selected = sourceMode == ImportSourceMode.FILE,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("import_pick_file_button"),
                    )
                    ObsidianSecondaryButton(
                        text = "لصق من الحافظة",
                        leadingIcon = Icons.Filled.ContentPaste,
                        onClick = {
                            sourceMode = ImportSourceMode.PASTE
                            val pasted = clipboard.getText()?.text.orEmpty()
                            if (pasted.isBlank()) {
                                onShowMessage("الحافظة فارغة.")
                            } else {
                                onDraftChange(pasted)
                                onValidate()
                            }
                        },
                        selected = sourceMode == ImportSourceMode.PASTE,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("import_paste_button"),
                    )
                }
            }
        }

        // Selected file pill or No-file hint
        if (state.importPackFileName != null) {
            item {
                ObsidianStatusBadge(
                    text = "المصدر: ${state.importPackFileName}",
                    tone = BadgeTone.ACCENT,
                    monospace = true,
                )
            }
        } else if (state.importDraftJson.isBlank() && state.validationResult == null) {
            item {
                com.widget.lab.ui.design.components.ObsidianTooltipBadge(
                    text = "لا يوجد ملف محدد بعد — اختر ملفاً من جهازك أو الصق كود JSON بالأسفل.",
                )
            }
        }

        // 4. JSON Code Editor & Quick Formatting Tools
        item {
            val lineCount = remember(state.importDraftJson) {
                if (state.importDraftJson.isEmpty()) 0 else state.importDraftJson.lines().size
            }
            ObsidianCollapsibleSection(
                title = "محرر كود المواصفة (JSON)",
                leadingIcon = Icons.Filled.Code,
                badgeText = if (lineCount > 0) "$lineCount سطر" else "جاهز",
                expanded = showRawEditor,
                onToggle = { showRawEditor = !showRawEditor },
            ) {
                ObsidianTextField(
                    value = state.importDraftJson,
                    onValueChange = onDraftChange,
                    placeholder = "{ \"format\": \"widget-spec\", \"version\": 1, ... }",
                    monospace = true,
                    singleLine = false,
                    minLines = 6,
                    maxLines = 14,
                    fieldModifier = Modifier.testTag("import_json_input"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
                ) {
                    ObsidianSecondaryButton(
                        text = "تنسيق",
                        leadingIcon = Icons.Filled.AutoFixHigh,
                        enabled = state.importDraftJson.isNotBlank(),
                        onClick = onFormatJson,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("import_format_button"),
                    )
                    ObsidianSecondaryButton(
                        text = "نسخ",
                        leadingIcon = Icons.Outlined.ContentCopy,
                        enabled = state.importDraftJson.isNotBlank(),
                        onClick = {
                            clipboard.setText(AnnotatedString(state.importDraftJson))
                            onShowMessage("تم نسخ الكود للحافظة.")
                        },
                        modifier = Modifier.weight(1f),
                    )
                    ObsidianSecondaryButton(
                        text = "مسح",
                        leadingIcon = Icons.Filled.DeleteOutline,
                        enabled = state.importDraftJson.isNotBlank(),
                        destructive = true,
                        onClick = { onDraftChange("") },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // 5. Validation & Live Preview Card
        item {
            AnimatedVisibility(
                visible = state.validationResult != null,
                enter = fadeIn(ObsidianMotion.stateSpec()) + expandVertically(ObsidianMotion.expandSpec()),
                exit = fadeOut(ObsidianMotion.stateSpec()) + shrinkVertically(ObsidianMotion.expandSpec()),
            ) {
                state.validationResult?.let { result ->
                    ValidationInspectionCard(
                        result = result,
                        state = state,
                        backdrop = backdrop,
                        onBackdropChange = { backdrop = it },
                        onCopyFixErrors = onCopyFixErrors,
                    )
                }
            }
        }

        // 6. Primary Validate & Save CTAs
        if (state.importDraftJson.isNotBlank()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                ) {
                    ObsidianSecondaryButton(
                        text = "فحص الكود",
                        leadingIcon = Icons.Filled.Verified,
                        onClick = onValidate,
                        modifier = Modifier
                            .weight(0.42f)
                            .testTag("import_validate_button"),
                    )
                    ObsidianPrimaryButton(
                        text = "حفظ في الاستوديو",
                        leadingIcon = Icons.Filled.Save,
                        onClick = onSave,
                        modifier = Modifier
                            .weight(0.58f)
                            .testTag("import_save_button"),
                    )
                }
            }
        }

        // 7. Helper link to Prompt Studio
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ObsidianShapes.card)
                    .clickable(onClick = onNavigateToPrompt),
                shape = ObsidianShapes.card,
                color = ObsidianColors.PrimarySurface,
                border = BorderStroke(1.dp, ObsidianColors.Divider),
            ) {
                Row(
                    modifier = Modifier.padding(ObsidianSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                ) {
                    Surface(
                        shape = ObsidianShapes.chip,
                        color = ObsidianColors.AccentSubtle,
                        border = BorderStroke(1.dp, ObsidianColors.AccentBorder),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = ObsidianColors.Accent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "لا تملك ملفاً جاهزاً؟",
                            style = ObsidianTypography.titleCompact,
                            color = ObsidianColors.PrimaryText,
                        )
                        Text(
                            text = "افتح مصمم البرومبت لتوليد كود JSON متوافق من أول مرة.",
                            style = ObsidianTypography.caption,
                            color = ObsidianColors.SecondaryText,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ImportStepStrip(currentStep: Int) {
    val steps = listOf("المصدر", "الإدخال", "الفحص", "الحفظ")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
    ) {
        steps.forEachIndexed { idx, label ->
            val stepNum = idx + 1
            val active = stepNum == currentStep
            val passed = stepNum < currentStep
            Surface(
                modifier = Modifier.weight(1f),
                shape = ObsidianShapes.chip,
                color = when {
                    active -> ObsidianColors.AccentSubtle
                    passed -> ObsidianColors.SuccessSubtle
                    else -> ObsidianColors.PrimarySurface
                },
                border = BorderStroke(
                    1.dp,
                    when {
                        active -> ObsidianColors.AccentBorder
                        passed -> ObsidianColors.SuccessBorder
                        else -> ObsidianColors.Divider
                    },
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = ObsidianSpacing.xs, vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "$stepNum. $label",
                        style = ObsidianTypography.micro.copy(
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = when {
                            active -> ObsidianColors.Accent
                            passed -> ObsidianColors.Success
                            else -> ObsidianColors.MutedText
                        },
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun ValidationInspectionCard(
    result: ValidationResult,
    state: MainUiState,
    backdrop: WallpaperBackdrop,
    onBackdropChange: (WallpaperBackdrop) -> Unit,
    onCopyFixErrors: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = ObsidianShapes.card,
        color = ObsidianColors.PrimarySurface,
        border = BorderStroke(
            1.dp,
            if (result.ok) ObsidianColors.SuccessBorder else ObsidianColors.ErrorBorder,
        ),
    ) {
        Column(
            modifier = Modifier.padding(ObsidianSpacing.md),
            verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
            ) {
                Icon(
                    imageVector = if (result.ok) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                    contentDescription = null,
                    tint = if (result.ok) ObsidianColors.Success else ObsidianColors.Error,
                    modifier = Modifier.size(22.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (result.ok) "المواصفة صالحة وجاهزة للاستوديو" else "تم اكتشاف ${result.errors.size} أخطاء",
                        style = ObsidianTypography.titleCompact,
                        color = if (result.ok) ObsidianColors.Success else ObsidianColors.Error,
                    )
                    result.meta?.let { meta ->
                        Text(
                            text = "${meta.name} · ${meta.cols}×${meta.rows} · ${meta.layerCount} طبقة · ${meta.paramCount} متغير",
                            style = ObsidianTypography.caption,
                            color = ObsidianColors.SecondaryText,
                        )
                    }
                }
            }

            if (result.ok && result.spec != null) {
                WallpaperPreviewStage(
                    spec = result.spec,
                    overrides = emptyMap(),
                    runtimeData = state.runtimeData.copy(assets = state.importPackAssets),
                    maxFrames = state.settings.maxFrames,
                    backdrop = backdrop,
                    onBackdropChange = onBackdropChange,
                    isPlaying = true,
                    compactPadding = true,
                )
            }

            if (result.errors.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs)) {
                    result.errors.forEach { issue ->
                        ValidationIssueCard(issue = issue, isError = true)
                    }
                }
                ObsidianSecondaryButton(
                    text = "نسخ الأخطاء للموديل لإصلاحها",
                    leadingIcon = Icons.Outlined.ContentCopy,
                    destructive = true,
                    onClick = onCopyFixErrors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("copy_fix_errors_button"),
                )
            }

            if (result.warnings.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs)) {
                    ObsidianStatusBadge(
                        text = "تحذيرات (${result.warnings.size}) — لا تمنع الحفظ",
                        tone = BadgeTone.WARNING,
                    )
                    result.warnings.forEach { issue ->
                        ValidationIssueCard(issue = issue, isError = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun ValidationIssueCard(issue: ValidationIssue, isError: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = ObsidianShapes.input,
        color = if (isError) ObsidianColors.ErrorSubtle else ObsidianColors.WarningSubtle,
        border = BorderStroke(1.dp, if (isError) ObsidianColors.ErrorBorder else ObsidianColors.WarningBorder),
    ) {
        Row(
            modifier = Modifier.padding(ObsidianSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = if (isError) Icons.Filled.ErrorOutline else Icons.Filled.WarningAmber,
                contentDescription = null,
                tint = if (isError) ObsidianColors.Error else ObsidianColors.Warning,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(16.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${issue.path} [${issue.code}]",
                    style = ObsidianTypography.monoMetric,
                    color = if (isError) ObsidianColors.Error else ObsidianColors.Warning,
                )
                Text(
                    text = issue.message,
                    style = ObsidianTypography.caption,
                    color = ObsidianColors.PrimaryText,
                )
            }
        }
    }
}
