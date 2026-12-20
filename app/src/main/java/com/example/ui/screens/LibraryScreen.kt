package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.example.data.ImportedWidget
import com.example.engine.GithubContributionsParser
import com.example.ui.MainUiState
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.components.WallpaperPreviewStage
import com.example.ui.theme.JetBrainsMonoFamily
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Composable
fun LibraryScreen(
    state: MainUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onEdit: (ImportedWidget) -> Unit,
    onPinToHome: (ImportedWidget) -> Unit,
    onDuplicate: (ImportedWidget) -> Unit,
    onRename: (ImportedWidget, String) -> Unit,
    onExport: (ImportedWidget) -> Unit,
    onDelete: (ImportedWidget) -> Unit,
    onRefreshGithub: (String?) -> Unit,
    onNavigateToImport: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var renameTarget by remember { mutableStateOf<ImportedWidget?>(null) }
    var deleteTarget by remember { mutableStateOf<ImportedWidget?>(null) }
    var showGithubDialog by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var backdrop by remember { mutableStateOf(WallpaperBackdrop.GRID) }

    val widgets = state.widgets
    val pagerState = rememberPagerState(pageCount = { widgets.size })
    val scope = rememberCoroutineScope()
    val currentWidget = widgets.getOrNull(pagerState.currentPage)

    val infinitePulse = rememberInfiniteTransition(label = "live_sync_pulse")
    val pulseAlpha by infinitePulse.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 700.dp)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Google Material 3 Expressive Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(42.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Widgets,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Widget Lab",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "${widgets.size} تصميم · ${state.boundAppWidgetsCount} مثبّت",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("topbar_theme_button"),
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = "تبديل المظهر الفاتح والداكن",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onOpenDiagnostics,
                modifier = Modifier.testTag("topbar_diagnostics_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.BugReport,
                    contentDescription = "التشخيص",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("topbar_settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "الإعدادات",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Expressive Status Strip with Live GitHub Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            AssistChip(
                onClick = { showGithubDialog = true },
                modifier = Modifier.testTag("github_status_pill"),
                shape = CircleShape,
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = if (state.settings.githubUser.isNotBlank()) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    labelColor = if (state.settings.githubUser.isNotBlank()) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                ),
                border = null,
                leadingIcon = {
                    if (state.isFetchingGithub) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                    } else {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (state.settings.githubUser.isNotBlank()) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = pulseAlpha)
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    },
                                ),
                        )
                    }
                },
                label = {
                    val streak = state.githubData?.streak?.current
                    val label = when {
                        state.settings.githubUser.isBlank() -> "ربط حساب GitHub"
                        streak != null -> "@${state.settings.githubUser} · ستريك $streak"
                        else -> "@${state.settings.githubUser}"
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                    )
                },
            )

            // Calm non-interactive visual indicator pills
            if (widgets.size > 1) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(widgets.size) { idx ->
                        val isSelected = idx == pagerState.currentPage
                        val pillWidth by animateDpAsState(
                            targetValue = if (isSelected) 20.dp else 6.dp,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium,
                            ),
                            label = "dot_w",
                        )
                        val pillColor by animateColorAsState(
                            targetValue = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant,
                            label = "dot_c",
                        )
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(pillWidth)
                                .clip(CircleShape)
                                .background(pillColor),
                        )
                    }
                }
            }
        }

        if (widgets.isEmpty()) {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                EmptyStudioCard(onAddClick = onNavigateToImport)
            }
        } else {
            // Focused full-width widget carousel (no cramped cropping)
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 16.dp),
                pageSpacing = 12.dp,
                modifier = Modifier.fillMaxWidth(),
            ) { page ->
                val item = widgets[page]
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                val scale = lerp(0.95f, 1f, 1f - pageOffset.coerceIn(0f, 1f))
                val alpha = lerp(0.75f, 1f, 1f - pageOffset.coerceIn(0f, 1f))

                WallpaperPreviewStage(
                    spec = item.spec,
                    overrides = item.overrides,
                    runtimeData = state.runtimeData,
                    maxFrames = minOf(state.settings.maxFrames + 20, 48),
                    backdrop = backdrop,
                    onBackdropChange = { backdrop = it },
                    isPlaying = page == pagerState.currentPage,
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        }
                        .testTag("widget_card_${item.id}"),
                )
            }

            // Quick Selector M3 Pill Strip
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                itemsIndexed(widgets, key = { _, w -> w.id }) { index, item ->
                    val selected = index == pagerState.currentPage
                    val bg by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerLow,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "pill_bg",
                    )
                    val fg by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "pill_fg",
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = bg,
                        tonalElevation = if (selected) 3.dp else 0.dp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { scope.launch { pagerState.animateScrollToPage(index) } },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = item.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = fg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${item.meta.cols}×${item.meta.rows}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = fg.copy(alpha = 0.78f),
                            )
                        }
                    }
                }
            }

            // Calm, Focused Inspector Card with 2 Primary CTAs + Overflow Menu
            currentWidget?.let { widget ->
                AnimatedContent(
                    targetState = widget,
                    transitionSpec = {
                        fadeIn(tween(200)).togetherWith(fadeOut(tween(140)))
                    },
                    label = "widget_inspector_swap",
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) { active ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = active.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${active.meta.cols}×${active.meta.rows} · ${active.meta.paramCount} متغير" +
                                            if (active.meta.description.isNotBlank()) " · ${active.meta.description}" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Box {
                                    IconButton(
                                        onClick = { showMoreMenu = true },
                                        modifier = Modifier.testTag("widget_more_menu_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MoreVert,
                                            contentDescription = "المزيد من الخيارات",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = showMoreMenu,
                                        onDismissRequest = { showMoreMenu = false },
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("إعادة تسمية") },
                                            leadingIcon = { Icon(Icons.Outlined.DriveFileRenameOutline, contentDescription = null) },
                                            onClick = {
                                                showMoreMenu = false
                                                renameTarget = active
                                            },
                                        )
                                        DropdownMenuItem(
                                            text = { Text("تكرار") },
                                            leadingIcon = { Icon(Icons.Outlined.ContentCopy, contentDescription = null) },
                                            onClick = {
                                                showMoreMenu = false
                                                onDuplicate(active)
                                            },
                                        )
                                        DropdownMenuItem(
                                            text = { Text("تصدير الملف") },
                                            leadingIcon = { Icon(Icons.Outlined.FileUpload, contentDescription = null) },
                                            onClick = {
                                                showMoreMenu = false
                                                onExport(active)
                                            },
                                        )
                                        DropdownMenuItem(
                                            text = { Text("حذف", color = MaterialTheme.colorScheme.error) },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Filled.Delete,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.error,
                                                )
                                            },
                                            onClick = {
                                                showMoreMenu = false
                                                deleteTarget = active
                                            },
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                SpringActionButton(
                                    onClick = { onEdit(active) },
                                    isPrimary = false,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("edit_widget_${active.id}"),
                                ) {
                                    Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("تخصيص", maxLines = 1)
                                }
                                SpringActionButton(
                                    onClick = { onPinToHome(active) },
                                    isPrimary = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pin_widget_${active.id}"),
                                ) {
                                    Icon(Icons.Filled.PushPin, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("تثبيت للشاشة", maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
    }

    if (showGithubDialog) {
        var userDraft by remember(state.settings.githubUser) { mutableStateOf(state.settings.githubUser) }
        val isValid = GithubContributionsParser.isValidUsername(userDraft)
        AlertDialog(
            onDismissRequest = { showGithubDialog = false },
            title = { Text("حساب GitHub للبيانات الحية") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "أدخل اسم المستخدم العام فقط (بدون توكن أو كلمة مرور).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = userDraft,
                        onValueChange = { userDraft = it.trim() },
                        label = { Text("اسم المستخدم") },
                        placeholder = { Text("مثال: torvalds") },
                        singleLine = true,
                        isError = userDraft.isNotBlank() && !isValid,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_github_input"),
                    )
                    state.githubData?.let { data ->
                        Text(
                            text = "آخر بيانات (@${data.user}): ستريك ${data.streak.current} · أطول ${data.streak.longest} · إجمالي ${data.total}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = isValid && !state.isFetchingGithub,
                    onClick = {
                        onRefreshGithub(userDraft)
                        showGithubDialog = false
                    },
                ) {
                    Text("حفظ وجلب الآن")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGithubDialog = false }) { Text("إغلاق") }
            },
        )
    }

    renameTarget?.let { target ->
        var text by remember(target.id) { mutableStateOf(target.displayName) }
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("إعادة تسمية الودجت") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { if (it.length <= 60) text = it },
                    label = { Text("الاسم الجديد") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(onClick = {
                    onRename(target, text)
                    renameTarget = null
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("إلغاء") }
            },
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("حذف الودجت؟") },
            text = { Text("سيتم حذف \"${target.displayName}\" وإلغاء ربطه من أي ودجت على الشاشة الرئيسية.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        onDelete(target)
                        deleteTarget = null
                    },
                ) { Text("حذف") }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("إلغاء") }
            },
        )
    }
}

@Composable
private fun SpringActionButton(
    onClick: () -> Unit,
    isPrimary: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "btn_spring",
    )
    val mod = modifier
        .height(48.dp)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    if (isPrimary) {
        Button(
            onClick = onClick,
            interactionSource = interaction,
            shape = CircleShape,
            modifier = mod,
            content = content,
        )
    } else {
        FilledTonalButton(
            onClick = onClick,
            interactionSource = interaction,
            shape = CircleShape,
            modifier = mod,
            content = content,
        )
    }
}

@Composable
private fun EmptyStudioCard(onAddClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(64.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Widgets,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(32.dp),
                    )
                }
            }
            Text("الاستوديو فارغ حالياً", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "استورد ملف .widget.json أو الصق تصميماً من الموديل لتخصيصه وتثبيته على شاشتك.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Button(onClick = onAddClick, shape = CircleShape) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("استيراد أول ودجت")
            }
        }
    }
}
