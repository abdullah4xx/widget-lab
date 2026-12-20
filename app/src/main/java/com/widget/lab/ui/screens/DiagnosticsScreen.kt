package com.widget.lab.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.widget.lab.data.DiagnosticLogEntry
import com.widget.lab.engine.EngineLimits
import com.widget.lab.engine.FrameBudget
import com.widget.lab.ui.MainUiState
import com.widget.lab.ui.design.colors.ObsidianColors
import com.widget.lab.ui.design.components.BadgeTone
import com.widget.lab.ui.design.components.ObsidianDialog
import com.widget.lab.ui.design.components.ObsidianEmptyState
import com.widget.lab.ui.design.components.ObsidianFilterChip
import com.widget.lab.ui.design.components.ObsidianIconButton
import com.widget.lab.ui.design.components.ObsidianPrimaryButton
import com.widget.lab.ui.design.components.ObsidianSearchField
import com.widget.lab.ui.design.components.ObsidianSecondaryButton
import com.widget.lab.ui.design.components.ObsidianSectionHeader
import com.widget.lab.ui.design.components.ObsidianStatusBadge
import com.widget.lab.ui.design.components.ObsidianToggle
import com.widget.lab.ui.design.components.ObsidianTooltipBadge
import com.widget.lab.ui.design.motion.ObsidianMotion
import com.widget.lab.ui.design.shapes.ObsidianShapes
import com.widget.lab.ui.design.spacing.ObsidianSpacing
import com.widget.lab.ui.design.typography.ObsidianTypography
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class LogLevelFilter(val label: String, val raw: String?) {
    ALL("الكل", null),
    INFO("INFO", "INFO"),
    WARN("WARN", "WARN"),
    ERROR("ERROR", "ERROR"),
}

@Composable
fun DiagnosticsScreen(
    state: MainUiState,
    onBack: () -> Unit,
    onRunBenchmark: () -> Unit,
    onCopyReport: () -> Unit,
    onClearLogs: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val metrics = state.deviceMetrics
    var simCols by remember { mutableIntStateOf(4) }
    var simRows by remember { mutableIntStateOf(2) }
    var simOpaque by remember { mutableStateOf(false) }

    var logFilter by remember { mutableStateOf(LogLevelFilter.ALL) }
    var logSearch by remember { mutableStateOf("") }
    var showClearLogsDialog by remember { mutableStateOf(false) }
    val expandedLogs = remember { mutableStateMapOf<Int, Boolean>() }

    val budget = remember(metrics, state.settings, simCols, simRows, simOpaque) {
        if (metrics != null) {
            FrameBudget.calculate(
                screenW = metrics.screenWidthPx,
                screenH = metrics.screenHeightPx,
                widgetW = (simCols * 80 * metrics.density * state.settings.resolutionScale).toInt(),
                widgetH = (simRows * 70 * metrics.density * state.settings.resolutionScale).toInt(),
                safety = state.settings.safetyFactor.toDouble(),
                opaque = simOpaque,
            )
        } else null
    }

    val filteredLogs = remember(state.logs, logFilter, logSearch) {
        val q = logSearch.trim().lowercase(Locale.US)
        state.logs.filter { entry ->
            val levelMatch = logFilter.raw == null || entry.level.equals(logFilter.raw, ignoreCase = true)
            val queryMatch = q.isEmpty() ||
                entry.message.lowercase(Locale.US).contains(q) ||
                entry.level.lowercase(Locale.US).contains(q)
            levelMatch && queryMatch
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 820.dp)
            .background(ObsidianColors.MainBackground),
    ) {
        // Fixed Header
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
                        contentDescription = "رجوع",
                        onClick = onBack,
                        modifier = Modifier.testTag("diagnostics_back_button"),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "التشخيص والقياس",
                            style = ObsidianTypography.title,
                            color = ObsidianColors.PrimaryText,
                        )
                        Text(
                            text = "tag: WidgetLab · engine ${EngineLimits.ENGINE_VERSION}",
                            style = ObsidianTypography.monoMetric,
                            color = ObsidianColors.MutedText,
                        )
                    }
                    ObsidianStatusBadge(
                        text = "${state.logs.size} سجل",
                        monospace = true,
                    )
                }
                HorizontalDivider(color = ObsidianColors.Divider, thickness = 1.dp)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = ObsidianSpacing.md,
                end = ObsidianSpacing.md,
                top = ObsidianSpacing.md,
                bottom = ObsidianSpacing.xxl,
            ),
            verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.md),
        ) {
            // 1. Copy Full Report CTA
            item {
                ObsidianPrimaryButton(
                    text = "نسخ تقرير التشخيص الكامل",
                    leadingIcon = Icons.Filled.ContentCopy,
                    onClick = onCopyReport,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("copy_diagnostics_report_button"),
                )
            }

            // 2. Status Summary Strip (Widgets, GitHub, Background Sync)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
                ) {
                    StatusTile(
                        title = "الودجات",
                        value = "${state.widgets.size} / ${state.boundAppWidgetsCount} نشط",
                        tone = BadgeTone.ACCENT,
                        modifier = Modifier.weight(1f),
                    )
                    StatusTile(
                        title = "GitHub",
                        value = if (state.settings.githubUser.isNotBlank()) "@${state.settings.githubUser}" else "غير مربوط",
                        tone = if (state.settings.githubUser.isNotBlank()) BadgeTone.SUCCESS else BadgeTone.NEUTRAL,
                        modifier = Modifier.weight(1f),
                    )
                    StatusTile(
                        title = "مهام الخلفية",
                        value = "كل ${state.settings.refreshIntervalMin}د",
                        tone = BadgeTone.NEUTRAL,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // 3. System Telemetry Card
            metrics?.let { m ->
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = ObsidianShapes.card,
                        color = ObsidianColors.PrimarySurface,
                        border = BorderStroke(1.dp, ObsidianColors.Divider),
                    ) {
                        Column(
                            modifier = Modifier.padding(ObsidianSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
                        ) {
                            ObsidianSectionHeader(
                                title = "حالة النظام والجهاز (T0)",
                                badge = "SDK ${m.sdkInt}",
                            )
                            HorizontalDivider(color = ObsidianColors.Divider, thickness = 1.dp)
                            TelemetryRow("الجهاز", "${m.manufacturer} ${m.model}")
                            TelemetryRow("النظام", "Android ${m.androidVersion} (${m.primaryAbi})")
                            TelemetryRow("واجهة التشغيل", m.colorOsHint)
                            TelemetryRow("اللانشر الافتراضي", m.defaultLauncher)
                            TelemetryRow("الشاشة", "${m.screenWidthPx}×${m.screenHeightPx}px · ${m.densityDpi}dpi")
                            TelemetryRow("آخر جلب GitHub", state.lastFetchSummary)
                        }
                    }
                }
            }

            // 4. RemoteViews Frame Budget Calculator
            budget?.let { b ->
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = ObsidianShapes.card,
                        color = ObsidianColors.PrimarySurface,
                        border = BorderStroke(1.dp, ObsidianColors.Divider),
                    ) {
                        Column(
                            modifier = Modifier.padding(ObsidianSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                        ) {
                            ObsidianSectionHeader(
                                title = "حاسبة ميزانية إطارات RemoteViews",
                                subtitle = "الحد الآمن لنقل الإطارات عبر Binder IPC (6×Sw×Sh)",
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs)) {
                                listOf(Triple("2×2", 2, 2), Triple("4×2", 4, 2), Triple("4×4", 4, 4)).forEach { (label, c, r) ->
                                    ObsidianFilterChip(
                                        label = label,
                                        selected = simCols == c && simRows == r,
                                        onClick = { simCols = c; simRows = r },
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "خلفية صلبة RGB_565 (توفير 50% ذاكرة)",
                                    style = ObsidianTypography.caption,
                                    color = ObsidianColors.SecondaryText,
                                )
                                ObsidianToggle(checked = simOpaque, onCheckedChange = { simOpaque = it })
                            }
                            HorizontalDivider(color = ObsidianColors.Divider, thickness = 1.dp)
                            TelemetryRow("أبعاد الإطار", "${b.widgetWidthPx}×${b.widgetHeightPx}px · ${b.bytesPerFrame / 1024} KB")
                            TelemetryRow("الميزانية المتاحة", "${b.budgetBytes / 1024} KB")
                            TelemetryRow("أقصى عدد إطارات", "${b.maxFrames} إطار")
                        }
                    }
                }
            }

            // 5. N2 Render Benchmark
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = ObsidianShapes.card,
                    color = ObsidianColors.PrimarySurface,
                    border = BorderStroke(1.dp, ObsidianColors.Divider),
                ) {
                    Column(
                        modifier = Modifier.padding(ObsidianSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                    ) {
                        ObsidianSectionHeader(
                            title = "اختبار سرعة الرسم (N2)",
                            subtitle = "الهدف: توليد إطارات الودجت في أقل من 2000ms.",
                        )
                        ObsidianSecondaryButton(
                            text = if (state.isBenchmarking) "جارٍ القياس..." else "تشغيل قياس الأداء الآن",
                            leadingIcon = Icons.Filled.Speed,
                            loading = state.isBenchmarking,
                            enabled = !state.isBenchmarking && state.widgets.isNotEmpty(),
                            onClick = onRunBenchmark,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("run_benchmark_button"),
                        )
                        state.benchmarkResult?.let { res ->
                            Surface(
                                shape = ObsidianShapes.input,
                                color = if (res.passesN2Target) ObsidianColors.SuccessSubtle else ObsidianColors.WarningSubtle,
                                border = BorderStroke(
                                    1.dp,
                                    if (res.passesN2Target) ObsidianColors.SuccessBorder else ObsidianColors.WarningBorder,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(ObsidianSpacing.sm),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = if (res.passesN2Target) ObsidianColors.Success else ObsidianColors.Warning,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "${res.framesRendered} إطار (${res.widthPx}×${res.heightPx}) في ${res.totalMs}ms · متوسط ${String.format(Locale.US, "%.1f", res.avgMsPerFrame)}ms",
                                        style = ObsidianTypography.monoMetric,
                                        color = if (res.passesN2Target) ObsidianColors.Success else ObsidianColors.Warning,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Background Tasks / ColorOS Advisory
            item {
                ObsidianTooltipBadge(
                    icon = Icons.Filled.BatteryAlert,
                    tone = BadgeTone.WARNING,
                    text = "ملاحظة لأجهزة Oppo / ColorOS: استثنِ Widget Lab من قيود البطارية لضمان تشغيل JobScheduler في الخلفية (كل ${state.settings.refreshIntervalMin} دقيقة). تحريك الإطارات يعمل مباشرة عبر ViewFlipper دون استهلاك معالج.",
                )
            }

            // 7. Searchable & Filterable Logs Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ObsidianSectionHeader(
                            title = "سجل الأحداث",
                            badge = "${filteredLogs.size}",
                            modifier = Modifier.weight(1f),
                        )
                        ObsidianIconButton(
                            icon = Icons.Filled.DeleteSweep,
                            contentDescription = "مسح السجل",
                            destructive = true,
                            contained = true,
                            enabled = state.logs.isNotEmpty(),
                            onClick = { showClearLogsDialog = true },
                            modifier = Modifier.testTag("clear_logs_button"),
                        )
                    }

                    ObsidianSearchField(
                        query = logSearch,
                        onQueryChange = { logSearch = it },
                        placeholder = "بحث داخل السجل...",
                        fieldModifier = Modifier.testTag("diagnostics_log_search"),
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs)) {
                        items(LogLevelFilter.entries) { filter ->
                            ObsidianFilterChip(
                                label = filter.label,
                                selected = logFilter == filter,
                                onClick = { logFilter = filter },
                                modifier = Modifier.testTag("log_filter_${filter.name.lowercase()}"),
                            )
                        }
                    }
                }
            }

            if (filteredLogs.isEmpty()) {
                item {
                    ObsidianEmptyState(
                        icon = Icons.Outlined.History,
                        title = if (state.logs.isEmpty()) "السجل فارغ" else "لا توجد سجلات مطابقة",
                        description = if (state.logs.isEmpty()) {
                            "ستظهر هنا أحداث الاستيراد، الجلب من GitHub، وأخطاء المحرك إن وجدت."
                        } else {
                            "جرّب تغيير مستوى التصفية أو مسح نص البحث."
                        },
                    )
                }
            } else {
                items(filteredLogs.take(40).withIndex().toList(), key = { (idx, item) -> "${item.timestampMillis}_$idx" }) { (idx, entry) ->
                    val expanded = expandedLogs[idx] == true
                    LogEntryCard(
                        entry = entry,
                        expanded = expanded,
                        onToggle = { expandedLogs[idx] = !expanded },
                    )
                }
            }
        }
    }

    if (showClearLogsDialog) {
        ObsidianDialog(
            title = "مسح سجل التشخيص؟",
            onDismissRequest = { showClearLogsDialog = false },
            confirmText = "مسح السجل",
            destructive = true,
            onConfirm = {
                showClearLogsDialog = false
                onClearLogs()
            },
        ) {
            Text(
                text = "سيتم حذف جميع سجلات الأحداث المسجلة (${state.logs.size} سجل) ولا يمكن التراجع عن ذلك.",
                style = ObsidianTypography.body,
                color = ObsidianColors.SecondaryText,
            )
        }
    }
}

@Composable
private fun StatusTile(
    title: String,
    value: String,
    tone: BadgeTone,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = ObsidianShapes.card,
        color = ObsidianColors.PrimarySurface,
        border = BorderStroke(1.dp, ObsidianColors.Divider),
    ) {
        Column(
            modifier = Modifier.padding(ObsidianSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.xxs),
        ) {
            Text(
                text = title,
                style = ObsidianTypography.micro,
                color = ObsidianColors.MutedText,
            )
            Text(
                text = value,
                style = ObsidianTypography.monoMetric,
                color = when (tone) {
                    BadgeTone.ACCENT -> ObsidianColors.Accent
                    BadgeTone.SUCCESS -> ObsidianColors.Success
                    BadgeTone.WARNING -> ObsidianColors.Warning
                    BadgeTone.ERROR -> ObsidianColors.Error
                    BadgeTone.NEUTRAL -> ObsidianColors.PrimaryText
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun LogEntryCard(
    entry: DiagnosticLogEntry,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val timeStr = remember(entry.timestampMillis) {
        SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(entry.timestampMillis))
    }
    val fullDateStr = remember(entry.timestampMillis) {
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(Date(entry.timestampMillis))
    }
    val tone = when (entry.level.uppercase(Locale.US)) {
        "ERROR" -> BadgeTone.ERROR
        "WARN" -> BadgeTone.WARNING
        else -> BadgeTone.ACCENT
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        shape = ObsidianShapes.input,
        color = ObsidianColors.PrimarySurface,
        border = BorderStroke(1.dp, ObsidianColors.Divider),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = ObsidianSpacing.sm, vertical = ObsidianSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
            ) {
                ObsidianStatusBadge(
                    text = entry.level,
                    tone = tone,
                    monospace = true,
                )
                Text(
                    text = timeStr,
                    style = ObsidianTypography.monoMetric,
                    color = ObsidianColors.MutedText,
                )
                Text(
                    text = entry.message,
                    style = ObsidianTypography.caption,
                    color = ObsidianColors.PrimaryText,
                    maxLines = if (expanded) 10 else 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = ObsidianColors.MutedText,
                    modifier = Modifier.size(16.dp),
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(ObsidianMotion.stateSpec()) + expandVertically(ObsidianMotion.expandSpec()),
                exit = fadeOut(ObsidianMotion.stateSpec()) + shrinkVertically(ObsidianMotion.expandSpec()),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = ObsidianSpacing.xxs),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    HorizontalDivider(color = ObsidianColors.Divider, thickness = 1.dp)
                    Spacer(Modifier.size(2.dp))
                    Text(
                        text = "time: $fullDateStr | level: ${entry.level}",
                        style = ObsidianTypography.monoMetric,
                        color = ObsidianColors.MutedText,
                    )
                    Text(
                        text = entry.message,
                        style = ObsidianTypography.code,
                        color = ObsidianColors.SecondaryText,
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = ObsidianTypography.caption,
            color = ObsidianColors.SecondaryText,
        )
        Text(
            text = value,
            style = ObsidianTypography.monoMetric,
            color = ObsidianColors.PrimaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
