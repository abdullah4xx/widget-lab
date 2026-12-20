package com.widget.lab.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.widget.lab.engine.BuiltInExamples
import com.widget.lab.engine.PromptBuilder
import com.widget.lab.ui.MainUiState
import com.widget.lab.ui.design.colors.ObsidianColors
import com.widget.lab.ui.design.components.BadgeTone
import com.widget.lab.ui.design.components.ObsidianCollapsibleSection
import com.widget.lab.ui.design.components.ObsidianFilterChip
import com.widget.lab.ui.design.components.ObsidianPrimaryButton
import com.widget.lab.ui.design.components.ObsidianSecondaryButton
import com.widget.lab.ui.design.components.ObsidianSectionHeader
import com.widget.lab.ui.design.components.ObsidianSettingRow
import com.widget.lab.ui.design.components.ObsidianStatusBadge
import com.widget.lab.ui.design.components.ObsidianTextField
import com.widget.lab.ui.design.components.ObsidianToggle
import com.widget.lab.ui.design.shapes.ObsidianShapes
import com.widget.lab.ui.design.spacing.ObsidianSpacing
import com.widget.lab.ui.design.typography.ObsidianTypography
import kotlinx.coroutines.delay

private val QUICK_IDEAS = listOf(
    "ودجت ستريك GitHub شفاف مع ثعبان أحمر",
    "رادار مطور يجمع GitHub والساعة وشعاع متحرك",
    "ساعة مدارية مسطحة مع نسبة البطارية",
    "بطاقة أمواج SVG بألوان هادئة مع الوقت واليوم",
)

@Composable
fun PromptScreen(
    state: MainUiState,
    onLoadExample: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboardManager.current
    var userRequest by remember { mutableStateOf("") }
    var includeGithub by remember { mutableStateOf(true) }
    var includeTime by remember { mutableStateOf(true) }
    var includeBattery by remember { mutableStateOf(true) }
    var showPreview by remember { mutableStateOf(false) }
    var justCopied by remember { mutableStateOf(false) }

    LaunchedEffect(justCopied) {
        if (justCopied) {
            delay(1800)
            justCopied = false
        }
    }

    val enabledSources = remember(includeGithub, includeTime, includeBattery) {
        buildSet {
            if (includeGithub) add("github")
            if (includeTime) add("time")
            if (includeBattery) add("battery")
        }
    }

    val assembledPrompt = remember(userRequest, state.settings.maxFrames, state.settings.maxFps, enabledSources) {
        PromptBuilder.buildModelPrompt(
            userRequest = userRequest,
            maxFrames = state.settings.maxFrames,
            maxFps = state.settings.maxFps,
            enabledSources = enabledSources,
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 820.dp)
            .testTag("prompt_list"),
        contentPadding = PaddingValues(
            start = ObsidianSpacing.md,
            end = ObsidianSpacing.md,
            top = ObsidianSpacing.md,
            bottom = ObsidianSpacing.xxl,
        ),
        verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.md),
    ) {
        // 1. Focused Header
        item {
            ObsidianSectionHeader(
                title = "مصمم البرومبت",
                subtitle = "صُغ فكرة الودجت واضبط مصادر البيانات، ثم انسخ البرومبت القياسي لأي نموذج ذكاء اصطناعي.",
                badge = "${state.settings.maxFrames}f · ${state.settings.maxFps}fps",
            )
        }

        // 2. Starter Ideas
        item {
            Column(verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs)) {
                Text(
                    text = "أفكار سريعة",
                    style = ObsidianTypography.caption,
                    color = ObsidianColors.SecondaryText,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs)) {
                    items(QUICK_IDEAS) { idea ->
                        ObsidianFilterChip(
                            label = idea,
                            selected = userRequest == idea,
                            onClick = { userRequest = idea },
                        )
                    }
                }
            }
        }

        // 3. Prompt Input
        item {
            ObsidianTextField(
                value = userRequest,
                onValueChange = { userRequest = it },
                label = "وصف الودجت المطلوب",
                placeholder = "مثال: ودجت عريض شفاف يعرض ستريك GitHub مع ثعبان أحمر...",
                singleLine = false,
                minLines = 3,
                maxLines = 5,
                fieldModifier = Modifier.testTag("prompt_request_input"),
            )
        }

        // 4. Data Source Toggles
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = ObsidianShapes.card,
                color = ObsidianColors.PrimarySurface,
                border = BorderStroke(1.dp, ObsidianColors.Divider),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ObsidianSpacing.md, vertical = ObsidianSpacing.sm),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "مصادر البيانات المسموحة",
                            style = ObsidianTypography.titleCompact,
                            color = ObsidianColors.PrimaryText,
                        )
                        ObsidianStatusBadge(
                            text = "${enabledSources.size} مفعّلة",
                            tone = if (enabledSources.isNotEmpty()) BadgeTone.ACCENT else BadgeTone.NEUTRAL,
                        )
                    }
                    HorizontalDivider(color = ObsidianColors.Divider, thickness = 1.dp)

                    ObsidianSettingRow(
                        title = "GitHub Contributions",
                        subtitle = "بيانات المساهمات، الستريك، وخريطة النشاط",
                        leadingIcon = Icons.Outlined.Hub,
                        showDivider = true,
                        trailingContent = {
                            ObsidianToggle(checked = includeGithub, onCheckedChange = { includeGithub = it })
                        },
                    )
                    ObsidianSettingRow(
                        title = "الوقت والتاريخ",
                        subtitle = "الساعة الرقمية أو العقارب واليوم الهجري/الميلادي",
                        leadingIcon = Icons.Filled.Schedule,
                        showDivider = true,
                        trailingContent = {
                            ObsidianToggle(checked = includeTime, onCheckedChange = { includeTime = it })
                        },
                    )
                    ObsidianSettingRow(
                        title = "حالة البطارية",
                        subtitle = "نسبة الشحن الحالية ومؤشر الاتصال بالشاحن",
                        leadingIcon = Icons.Filled.BatteryChargingFull,
                        trailingContent = {
                            ObsidianToggle(checked = includeBattery, onCheckedChange = { includeBattery = it })
                        },
                    )
                }
            }
        }

        // 5. Primary Copy CTA
        item {
            ObsidianPrimaryButton(
                text = if (justCopied) "تم النسخ بنجاح" else "نسخ البرومبت الجاهز للموديل",
                leadingIcon = if (justCopied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                containerColor = if (justCopied) ObsidianColors.Success else ObsidianColors.Accent,
                onClick = {
                    clipboard.setText(AnnotatedString(assembledPrompt))
                    justCopied = true
                    onShowMessage("تم نسخ البرومبت الكامل إلى الحافظة!")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("copy_model_prompt_button"),
            )
        }

        // 6. Collapsible Generated Prompt Inspector
        item {
            ObsidianCollapsibleSection(
                title = "معاينة نص البرومبت الكامل",
                leadingIcon = Icons.Outlined.AutoAwesome,
                badgeText = "${assembledPrompt.length} حرف",
                expanded = showPreview,
                onToggle = { showPreview = !showPreview },
            ) {
                Text(
                    text = assembledPrompt,
                    style = ObsidianTypography.code,
                    color = ObsidianColors.SecondaryText,
                )
            }
        }

        // 7. Verified Templates
        item {
            ObsidianSectionHeader(
                title = "قوالب مرجعية جاهزة",
                subtitle = "افتح أي قالب مباشرة في شاشة الاستيراد لتجربته أو تخصيصه.",
                badge = "${BuiltInExamples.ALL.size}",
            )
        }

        items(BuiltInExamples.ALL, key = { it.id }) { ex ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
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
                        color = ObsidianColors.SecondarySurface,
                        border = BorderStroke(1.dp, ObsidianColors.Divider),
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Code,
                                contentDescription = null,
                                tint = ObsidianColors.Accent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = ex.titleAr,
                            style = ObsidianTypography.titleCompact,
                            color = ObsidianColors.PrimaryText,
                        )
                        Text(
                            text = ex.subtitleAr,
                            style = ObsidianTypography.caption,
                            color = ObsidianColors.SecondaryText,
                        )
                    }
                    ObsidianSecondaryButton(
                        text = "تجربة",
                        leadingIcon = Icons.Filled.PlayArrow,
                        onClick = { onLoadExample(ex.json) },
                    )
                }
            }
        }
    }
}
