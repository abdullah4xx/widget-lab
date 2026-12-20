package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppSettings
import com.example.data.ThemeMode
import com.example.engine.EngineLimits
import com.example.engine.GithubContributionsParser
import com.example.ui.MainUiState
import com.example.ui.design.colors.ObsidianColors
import com.example.ui.design.components.BadgeTone
import com.example.ui.design.components.ObsidianIconButton
import com.example.ui.design.components.ObsidianPrimaryButton
import com.example.ui.design.components.ObsidianSecondaryButton
import com.example.ui.design.components.ObsidianSectionHeader
import com.example.ui.design.components.ObsidianSettingRow
import com.example.ui.design.components.ObsidianSlider
import com.example.ui.design.components.ObsidianStatusBadge
import com.example.ui.design.components.ObsidianTextField
import com.example.ui.design.shapes.ObsidianShapes
import com.example.ui.design.spacing.ObsidianSpacing
import com.example.ui.design.typography.ObsidianTypography
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: MainUiState,
    onBack: () -> Unit,
    onSaveSettings: (AppSettings) -> Unit,
    onTestFetchGithub: (String) -> Unit,
    onClearCache: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var githubUser by remember(state.settings.githubUser) { mutableStateOf(state.settings.githubUser) }
    var refreshMin by remember(state.settings.refreshIntervalMin) { mutableIntStateOf(state.settings.refreshIntervalMin) }
    var maxFrames by remember(state.settings.maxFrames) { mutableIntStateOf(state.settings.maxFrames) }
    var maxFps by remember(state.settings.maxFps) { mutableIntStateOf(state.settings.maxFps) }
    var resScale by remember(state.settings.resolutionScale) { mutableFloatStateOf(state.settings.resolutionScale) }
    var safety by remember(state.settings.safetyFactor) { mutableFloatStateOf(state.settings.safetyFactor) }
    var language by remember(state.settings.language) { mutableStateOf(state.settings.language) }

    val userValid = githubUser.isBlank() || GithubContributionsParser.isValidUsername(githubUser)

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
                        modifier = Modifier.testTag("settings_back_button"),
                    )
                    Text(
                        text = "الإعدادات",
                        style = ObsidianTypography.title,
                        color = ObsidianColors.PrimaryText,
                        modifier = Modifier.weight(1f),
                    )
                    ObsidianStatusBadge(
                        text = "Obsidian Dark",
                        tone = BadgeTone.NEUTRAL,
                        monospace = true,
                    )
                }
                HorizontalDivider(color = ObsidianColors.Divider, thickness = 1.dp)
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("settings_list"),
            contentPadding = PaddingValues(
                start = ObsidianSpacing.md,
                end = ObsidianSpacing.md,
                top = ObsidianSpacing.md,
                bottom = ObsidianSpacing.xxl,
            ),
            verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.lg),
        ) {
            // 1. General Overview
            item {
                Column(verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm)) {
                    ObsidianSectionHeader(
                        title = "عام",
                        subtitle = "حالة الاستوديو ومظهر الواجهة الداكن الثابت.",
                    )
                    Surface(
                        shape = ObsidianShapes.card,
                        color = ObsidianColors.PrimarySurface,
                        border = BorderStroke(1.dp, ObsidianColors.Divider),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            ObsidianSettingRow(
                                title = "الهوية البصرية",
                                subtitle = "Obsidian Creative Studio (وضع داكن دائم)",
                                leadingIcon = Icons.Outlined.Widgets,
                                showDivider = true,
                                trailingContent = {
                                    ObsidianStatusBadge(text = "Active", tone = BadgeTone.ACCENT, monospace = true)
                                },
                            )
                            ObsidianSettingRow(
                                title = "ملفات الاستوديو النشطة",
                                subtitle = "التصاميم المحفوظة والودجات المرتبطة بالشاشة الرئيسية",
                                leadingIcon = Icons.Outlined.Info,
                                valueText = "${state.widgets.size} / ${state.boundAppWidgetsCount}",
                            )
                        }
                    }
                }
            }

            // 2. Language Selection
            item {
                Column(verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm)) {
                    ObsidianSectionHeader(
                        title = if (language == "en") "Language & Localization" else "اللغة والمنطقة",
                        subtitle = if (language == "en") "Choose app display language (English / Arabic)" else "اختر لغة عرض التطبيق (العربية / English)",
                    )
                    Surface(
                        shape = ObsidianShapes.card,
                        color = ObsidianColors.PrimarySurface,
                        border = BorderStroke(1.dp, ObsidianColors.Divider),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(ObsidianSpacing.md),
                            horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ObsidianSecondaryButton(
                                text = "العربية",
                                onClick = { language = "ar" },
                                modifier = Modifier.weight(1f),
                            )
                            ObsidianSecondaryButton(
                                text = "English",
                                onClick = { language = "en" },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // 2. GitHub Integration
            item {
                Column(verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm)) {
                    ObsidianSectionHeader(
                        title = "حساب GitHub",
                        subtitle = "جلب المساهمات والستريك من الملف العام بدون توكن.",
                        badge = if (state.settings.githubUser.isNotBlank()) "@${state.settings.githubUser}" else null,
                    )
                    Surface(
                        shape = ObsidianShapes.card,
                        color = ObsidianColors.PrimarySurface,
                        border = BorderStroke(1.dp, ObsidianColors.Divider),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(ObsidianSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                        ) {
                            ObsidianTextField(
                                value = githubUser,
                                onValueChange = { githubUser = it.trim() },
                                label = "اسم المستخدم على GitHub",
                                placeholder = "torvalds",
                                isError = !userValid,
                                supportingText = if (!userValid) {
                                    "يُسمح بالحروف الإنجليزية والأرقام والشرطة المفردة فقط."
                                } else {
                                    "آخر حالة: ${state.lastFetchSummary}"
                                },
                                monospace = true,
                                leadingIcon = Icons.Outlined.Hub,
                                fieldModifier = Modifier.testTag("settings_github_input"),
                            )
                            ObsidianSecondaryButton(
                                text = if (state.isFetchingGithub) "جارٍ جلب البيانات..." else "حفظ وجلب المساهمات الآن",
                                leadingIcon = Icons.Filled.Refresh,
                                loading = state.isFetchingGithub,
                                enabled = githubUser.isNotBlank() && userValid && !state.isFetchingGithub,
                                onClick = { onTestFetchGithub(githubUser) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_fetch_github_button"),
                            )
                        }
                    }
                }
            }

            // 3. Performance & Budget Limits
            item {
                Column(verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm)) {
                    ObsidianSectionHeader(
                        title = "الأداء وميزانية الودجت",
                        subtitle = "اضبط سقف الإطارات والذاكرة لتوافق قيود Launcher / RemoteViews.",
                    )
                    Surface(
                        shape = ObsidianShapes.card,
                        color = ObsidianColors.PrimarySurface,
                        border = BorderStroke(1.dp, ObsidianColors.Divider),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(ObsidianSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.md),
                        ) {
                            SettingSliderRow(
                                label = "فاصل التحديث التلقائي",
                                valueText = "$refreshMin دقيقة",
                                value = refreshMin.toFloat(),
                                range = 15f..120f,
                                onValueChange = { refreshMin = (it / 15f).roundToInt() * 15 },
                            )
                            SettingSliderRow(
                                label = "أقصى عدد إطارات (max_frames)",
                                valueText = "$maxFrames إطار",
                                value = maxFrames.toFloat(),
                                range = 4f..120f,
                                onValueChange = { maxFrames = it.roundToInt() },
                            )
                            SettingSliderRow(
                                label = "أقصى سرعة إطارات (max_fps)",
                                valueText = "$maxFps fps",
                                value = maxFps.toFloat(),
                                range = 1f..60f,
                                onValueChange = { maxFps = it.roundToInt() },
                            )
                            SettingSliderRow(
                                label = "معامل دقة الرسم",
                                valueText = "${(resScale * 100).roundToInt()}%",
                                value = resScale,
                                range = 0.5f..2.0f,
                                onValueChange = { resScale = it },
                            )
                            SettingSliderRow(
                                label = "معامل الأمان لذاكرة الشاشة",
                                valueText = "${(safety * 100).roundToInt()}%",
                                value = safety,
                                range = 0.25f..0.8f,
                                onValueChange = { safety = it },
                            )

                            ObsidianPrimaryButton(
                                text = "حفظ الإعدادات وتحديث الودجات",
                                leadingIcon = Icons.Filled.Save,
                                enabled = userValid,
                                onClick = {
                                    onSaveSettings(
                                        AppSettings(
                                            githubUser = githubUser,
                                            refreshIntervalMin = refreshMin,
                                            maxFrames = maxFrames,
                                            maxFps = maxFps,
                                            resolutionScale = resScale,
                                            safetyFactor = safety,
                                            themeMode = ThemeMode.DARK,
                                            useDynamicColor = false,
                                            language = language,
                                        ),
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_save_button"),
                            )
                        }
                    }
                }
            }

            // 4. Storage & Cache
            item {
                Column(verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm)) {
                    ObsidianSectionHeader(
                        title = "التخزين",
                        subtitle = "إدارة كاش الإطارات المؤقت للودجات.",
                        badge = "${state.frameCacheBytes / 1024} KB",
                    )
                    Surface(
                        shape = ObsidianShapes.card,
                        color = ObsidianColors.PrimarySurface,
                        border = BorderStroke(1.dp, ObsidianColors.Divider),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(ObsidianSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                        ) {
                            ObsidianSettingRow(
                                title = "مساحة كاش الإطارات الحالية",
                                subtitle = "يُعاد توليد الإطارات تلقائياً عند تحديث أي ودجت",
                                leadingIcon = Icons.Outlined.Storage,
                                valueText = "${state.frameCacheBytes / 1024} KB",
                            )
                            ObsidianSecondaryButton(
                                text = "مسح كاش الإطارات",
                                leadingIcon = Icons.Filled.CleaningServices,
                                onClick = onClearCache,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_clear_cache_button"),
                            )
                        }
                    }
                }
            }

            // 5. Diagnostics Shortcut
            item {
                Column(verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm)) {
                    ObsidianSectionHeader(title = "التشخيص")
                    Surface(
                        shape = ObsidianShapes.card,
                        color = ObsidianColors.PrimarySurface,
                        border = BorderStroke(1.dp, ObsidianColors.Divider),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        ObsidianSettingRow(
                            title = "فتح لوحة التشخيص والقياس",
                            subtitle = "معلومات النظام، قياس سرعة الرسم N2، وسجل الأحداث الكامل",
                            leadingIcon = Icons.Outlined.BugReport,
                            onClick = onOpenDiagnostics,
                            trailingContent = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = ObsidianColors.SecondaryText,
                                )
                            },
                        )
                    }
                }
            }

            // 6. About
            item {
                Column(verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm)) {
                    ObsidianSectionHeader(title = "حول التطبيق")
                    Surface(
                        shape = ObsidianShapes.card,
                        color = ObsidianColors.PrimarySurface,
                        border = BorderStroke(1.dp, ObsidianColors.Divider),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            ObsidianSettingRow(
                                title = "Widget Lab",
                                subtitle = "استوديو تصميم وتشغيل ودجات أندرويد المخصصة",
                                leadingIcon = Icons.Outlined.Memory,
                                valueText = "v${EngineLimits.ENGINE_VERSION}",
                                showDivider = true,
                            )
                            ObsidianSettingRow(
                                title = "مواصفة المحرك المدعومة",
                                subtitle = "صيغة ملفات .widget.json و .widgetpack",
                                valueText = "spec v${EngineLimits.SUPPORTED_SPEC_VERSION}",
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.xxs)) {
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
            ObsidianStatusBadge(
                text = valueText,
                tone = BadgeTone.ACCENT,
                monospace = true,
            )
        }
        ObsidianSlider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
        )
    }
}
