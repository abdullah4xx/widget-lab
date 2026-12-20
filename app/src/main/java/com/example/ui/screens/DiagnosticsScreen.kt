package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.EngineLimits
import com.example.engine.FrameBudget
import com.example.ui.MainUiState
import com.example.ui.theme.JetBrainsMonoFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 700.dp),
    ) {
        CenterAlignedTopAppBar(
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent),
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("diagnostics_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                }
            },
            title = {
                Text("التشخيص والقياس", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            },
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Button(
                    onClick = onCopyReport,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("copy_diagnostics_report_button"),
                    shape = CircleShape,
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("انسخ تقرير التشخيص الكامل")
                }
            }

            metrics?.let { m ->
                item {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("معلومات الجهاز الفعلية (T0)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            TelemetryRow("الجهاز", "${m.manufacturer} ${m.model}")
                            TelemetryRow("النظام", "Android ${m.androidVersion} (SDK ${m.sdkInt})")
                            TelemetryRow("واجهة النظام", m.colorOsHint)
                            TelemetryRow("اللانشر الافتراضي", m.defaultLauncher)
                            TelemetryRow("الشاشة", "${m.screenWidthPx}×${m.screenHeightPx}px · ${m.densityDpi}dpi")
                            TelemetryRow("المعمارية (ABI)", m.primaryAbi)
                            TelemetryRow("نسخة المحرك", "${EngineLimits.ENGINE_VERSION} (spec v${EngineLimits.SUPPORTED_SPEC_VERSION})")
                            TelemetryRow("آخر جلب GitHub", state.lastFetchSummary)
                        }
                    }
                }
            }

            budget?.let { b ->
                item {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("حاسبة ميزانية إطارات RemoteViews (6×Sw×Sh)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(Triple("2×2", 2, 2), Triple("4×2", 4, 2), Triple("4×4", 4, 4)).forEach { (label, c, r) ->
                                    FilterChip(
                                        selected = simCols == c && simRows == r,
                                        onClick = { simCols = c; simRows = r },
                                        label = { Text(label) },
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("خلفية صلبة RGB_565 (توفير 50% ذاكرة)", style = MaterialTheme.typography.bodySmall)
                                Switch(checked = simOpaque, onCheckedChange = { simOpaque = it })
                            }
                            TelemetryRow("حجم الإطار الواحد", "${b.widgetWidthPx}×${b.widgetHeightPx}px · ${b.bytesPerFrame / 1024} KB")
                            TelemetryRow("الميزانية بعد الأمان (${(state.settings.safetyFactor * 100).toInt()}%)", "${b.budgetBytes / 1024} KB")
                            TelemetryRow("أقصى عدد إطارات", "${b.maxFrames} إطار")
                        }
                    }
                }
            }

            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("اختبار سرعة الرسم الفعلي (N2)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "الهدف: تحويل الودجت لإطارات في أقل من ثانيتين على جهازك.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FilledTonalButton(
                            onClick = onRunBenchmark,
                            enabled = !state.isBenchmarking && state.widgets.isNotEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("run_benchmark_button"),
                            shape = CircleShape,
                        ) {
                            if (state.isBenchmarking) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("جارٍ القياس...")
                            } else {
                                Text("تشغيل قياس الأداء الآن")
                            }
                        }
                        state.benchmarkResult?.let { res ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = if (res.passesN2Target) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "${res.framesRendered} إطار (${res.widthPx}×${res.heightPx}) في ${res.totalMs}ms · متوسط ${String.format("%.1f", res.avgMsPerFrame)}ms/إطار",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = if (res.passesN2Target) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                                )
                            }
                        }
                    }
                }
            }

            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(Icons.Filled.BatteryAlert, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "ملاحظة لأجهزة Oppo / ColorOS",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                            Text(
                                text = "لضمان عدم إيقاف تحديث البيانات في الخلفية، استثنِ Widget Lab من تحسين البطارية (إعدادات البطارية ← استخدام الطاقة في الخلفية). الحركة نفسها تُقلّب تلقائياً بواسطة اللانشر عبر ViewFlipper.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.88f),
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("سجل الأحداث (tag: WidgetLab)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onClearLogs) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = "مسح السجل")
                    }
                }
            }

            if (state.logs.isEmpty()) {
                item {
                    Text("لا توجد سجلات بعد.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                items(state.logs.take(25)) { entry ->
                    val timeStr = remember(entry.timestampMillis) {
                        SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(entry.timestampMillis))
                    }
                    val color = when (entry.level) {
                        "ERROR" -> MaterialTheme.colorScheme.error
                        "WARN" -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.primary
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "$timeStr ${entry.level}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = color,
                            )
                            Text(
                                text = entry.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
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
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily, fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
