package com.example.ui.screens

import android.os.Build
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.data.AppSettings
import com.example.data.ThemeMode
import com.example.engine.EngineLimits
import com.example.engine.GithubContributionsParser
import com.example.ui.MainUiState
import com.example.ui.theme.JetBrainsMonoFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: MainUiState,
    onBack: () -> Unit,
    onSaveSettings: (AppSettings) -> Unit,
    onTestFetchGithub: (String) -> Unit,
    onClearCache: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var githubUser by remember(state.settings.githubUser) { mutableStateOf(state.settings.githubUser) }
    var refreshMin by remember(state.settings.refreshIntervalMin) { mutableIntStateOf(state.settings.refreshIntervalMin) }
    var maxFrames by remember(state.settings.maxFrames) { mutableIntStateOf(state.settings.maxFrames) }
    var maxFps by remember(state.settings.maxFps) { mutableIntStateOf(state.settings.maxFps) }
    var resScale by remember(state.settings.resolutionScale) { mutableFloatStateOf(state.settings.resolutionScale) }
    var safety by remember(state.settings.safetyFactor) { mutableFloatStateOf(state.settings.safetyFactor) }
    var themeMode by remember(state.settings.themeMode) { mutableStateOf(state.settings.themeMode) }
    var useDynamic by remember(state.settings.useDynamicColor) { mutableStateOf(state.settings.useDynamicColor) }

    val userValid = githubUser.isBlank() || GithubContributionsParser.isValidUsername(githubUser)

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 700.dp),
    ) {
        CenterAlignedTopAppBar(
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent),
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                }
            },
            title = {
                Text("الإعدادات", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            },
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Material 3 Appearance & Dynamic Color section
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("مظهر Material 3", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            ThemeMode.entries.forEachIndexed { idx, mode ->
                                SegmentedButton(
                                    selected = themeMode == mode,
                                    onClick = {
                                        themeMode = mode
                                        onSaveSettings(
                                            state.settings.copy(
                                                themeMode = mode,
                                                useDynamicColor = useDynamic,
                                            ),
                                        )
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = ThemeMode.entries.size),
                                ) {
                                    Text(mode.labelAr)
                                }
                            }
                        }

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("ألوان Material You الديناميكية", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text("اقتباس ألوان التطبيق تلقائياً من خلفية الهاتف", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(
                                    checked = useDynamic,
                                    onCheckedChange = {
                                        useDynamic = it
                                        onSaveSettings(state.settings.copy(themeMode = themeMode, useDynamicColor = it))
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // GitHub section
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("حساب GitHub (عام بدون توكن)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = githubUser,
                            onValueChange = { githubUser = it.trim() },
                            label = { Text("اسم المستخدم على GitHub") },
                            placeholder = { Text("مثال: torvalds") },
                            singleLine = true,
                            isError = !userValid,
                            supportingText = {
                                if (!userValid) {
                                    Text("يُسمح بالحروف الإنجليزية والأرقام والشرطة المفردة فقط.")
                                } else {
                                    Text("البيانات تُجلب من الصفحة العامة فقط بدون أي صلاحيات أو كلمات مرور.")
                                }
                            },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_github_input"),
                        )
                        FilledTonalButton(
                            onClick = { onTestFetchGithub(githubUser) },
                            enabled = githubUser.isNotBlank() && userValid && !state.isFetchingGithub,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_fetch_github_button"),
                            shape = CircleShape,
                        ) {
                            if (state.isFetchingGithub) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("جارٍ الجلب...")
                            } else {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("حفظ وجلب مساهمات GitHub الآن")
                            }
                        }
                    }
                }
            }

            // Performance & RemoteViews limits
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("حدود الحركة والذاكرة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                        LabeledSlider(
                            label = "فاصل التحديث التلقائي",
                            valueText = "$refreshMin دقيقة",
                            value = refreshMin.toFloat(),
                            range = 15f..120f,
                            onValueChange = { refreshMin = (it / 15f).roundToInt() * 15 },
                        )
                        LabeledSlider(
                            label = "أقصى عدد إطارات (max_frames)",
                            valueText = "$maxFrames إطار",
                            value = maxFrames.toFloat(),
                            range = 4f..32f,
                            onValueChange = { maxFrames = it.roundToInt() },
                        )
                        LabeledSlider(
                            label = "أقصى سرعة إطارات (max_fps)",
                            valueText = "$maxFps fps",
                            value = maxFps.toFloat(),
                            range = 1f..10f,
                            onValueChange = { maxFps = it.roundToInt() },
                        )
                        LabeledSlider(
                            label = "معامل دقة الرسم",
                            valueText = "${(resScale * 100).roundToInt()}%",
                            value = resScale,
                            range = 0.4f..1.0f,
                            onValueChange = { resScale = it },
                        )
                        LabeledSlider(
                            label = "معامل الأمان لذاكرة الشاشة",
                            valueText = "${(safety * 100).roundToInt()}%",
                            value = safety,
                            range = 0.25f..0.8f,
                            onValueChange = { safety = it },
                        )

                        Button(
                            onClick = {
                                onSaveSettings(
                                    AppSettings(
                                        githubUser = githubUser,
                                        refreshIntervalMin = refreshMin,
                                        maxFrames = maxFrames,
                                        maxFps = maxFps,
                                        resolutionScale = resScale,
                                        safetyFactor = safety,
                                        themeMode = themeMode,
                                        useDynamicColor = useDynamic,
                                    ),
                                )
                            },
                            enabled = userValid,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_save_button"),
                            shape = CircleShape,
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("حفظ الإعدادات وتحديث الودجات")
                        }
                    }
                }
            }

            // Storage cache maintenance
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("التخزين والكاش", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "حجم كاش الإطارات الحالي: ${state.frameCacheBytes / 1024} كيلوبايت",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        OutlinedButton(
                            onClick = onClearCache,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_clear_cache_button"),
                            shape = CircleShape,
                        ) {
                            Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("مسح كاش الإطارات")
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Widget Lab · المحرك ${EngineLimits.ENGINE_VERSION} · صيغة widget-spec v${EngineLimits.SUPPORTED_SPEC_VERSION}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range)
    }
}
