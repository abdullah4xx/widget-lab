package com.widget.lab.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.widget.lab.data.ImportedWidget
import com.widget.lab.engine.LayerSpec
import com.widget.lab.ui.MainUiState
import com.widget.lab.ui.components.WallpaperBackdrop
import com.widget.lab.ui.components.WallpaperPreviewStage
import com.widget.lab.ui.components.WidgetThumbnailPreview
import com.widget.lab.ui.design.colors.ObsidianColors
import com.widget.lab.ui.design.components.BadgeTone
import com.widget.lab.ui.design.components.ObsidianEmptyState
import com.widget.lab.ui.design.components.ObsidianErrorState
import com.widget.lab.ui.design.components.ObsidianFilterChip
import com.widget.lab.ui.design.components.ObsidianIconButton
import com.widget.lab.ui.design.components.ObsidianLoadingSkeleton
import com.widget.lab.ui.design.components.ObsidianPrimaryButton
import com.widget.lab.ui.design.components.ObsidianProgressIndicator
import com.widget.lab.ui.design.components.ObsidianSearchField
import com.widget.lab.ui.design.components.ObsidianSecondaryButton
import com.widget.lab.ui.design.components.ObsidianStatusBadge
import com.widget.lab.ui.design.motion.ObsidianMotion
import com.widget.lab.ui.design.shapes.ObsidianShapes
import com.widget.lab.ui.design.spacing.ObsidianSpacing
import com.widget.lab.ui.design.typography.ObsidianTypography

private enum class StudioFilter(val label: String) {
    ALL("الكل"),
    ANIMATED("متحرك"),
    GITHUB("GitHub"),
    PINNED("مثبّت"),
    SIZE_2X2("2×2"),
    SIZE_4X2("4×2"),
}

@Composable
fun LibraryScreen(
    state: MainUiState,
    onEdit: (ImportedWidget) -> Unit,
    onPinToHome: (ImportedWidget) -> Unit,
    onDuplicate: (ImportedWidget) -> Unit,
    onRename: (ImportedWidget, String) -> Unit,
    onExport: (ImportedWidget) -> Unit,
    onDelete: (ImportedWidget) -> Unit,
    onRefreshGithub: (String?) -> Unit,
    onRetryLoad: () -> Unit,
    onNavigateToImport: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var activeFilter by rememberSaveable { mutableStateOf(StudioFilter.ALL) }
    var selectedWidgetId by rememberSaveable { mutableStateOf<String?>(null) }
    var showLiveStage by rememberSaveable { mutableStateOf(false) }
    var backdrop by remember { mutableStateOf(WallpaperBackdrop.GRID) }

    var renameTarget by remember { mutableStateOf<ImportedWidget?>(null) }
    var deleteTarget by remember { mutableStateOf<ImportedWidget?>(null) }
    var showGithubDialog by remember { mutableStateOf(false) }

    val allWidgets = state.widgets
    val filteredWidgets = remember(allWidgets, searchQuery, activeFilter, state.boundWidgetIds) {
        allWidgets.filter { item ->
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                item.displayName.lowercase().contains(q) ||
                item.meta.description.lowercase().contains(q) ||
                "${item.meta.cols}x${item.meta.rows}".contains(q)

            val isAnimated = item.spec.animation.fps > 1 ||
                item.spec.layers.any { it is LayerSpec.Snake } ||
                item.spec.animation.duration > 0f
            val usesGithub = item.specJson.contains("github.", ignoreCase = true) ||
                item.spec.layers.any { it is LayerSpec.Grid || it is LayerSpec.Snake }
            val isPinned = item.id in state.boundWidgetIds

            val matchesFilter = when (activeFilter) {
                StudioFilter.ALL -> true
                StudioFilter.ANIMATED -> isAnimated
                StudioFilter.GITHUB -> usesGithub
                StudioFilter.PINNED -> isPinned
                StudioFilter.SIZE_2X2 -> item.meta.cols == 2 && item.meta.rows == 2
                StudioFilter.SIZE_4X2 -> item.meta.cols == 4 && item.meta.rows == 2
            }
            matchesQuery && matchesFilter
        }
    }

    val selectedWidget = remember(filteredWidgets, selectedWidgetId) {
        filteredWidgets.firstOrNull { it.id == selectedWidgetId } ?: filteredWidgets.firstOrNull()
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 880.dp),
    ) {
        val columns = if (maxWidth >= 560.dp) 2 else 1

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("studio_library_list"),
            contentPadding = PaddingValues(
                start = ObsidianSpacing.md,
                end = ObsidianSpacing.md,
                top = ObsidianSpacing.sm,
                bottom = ObsidianSpacing.xxl,
            ),
            verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.md),
        ) {
            // 1. Sleek Studio Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                ) {
                    Surface(
                        shape = ObsidianShapes.card,
                        color = ObsidianColors.SecondarySurface,
                        border = BorderStroke(1.dp, ObsidianColors.AccentBorder),
                        modifier = Modifier.size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Widgets,
                                contentDescription = null,
                                tint = ObsidianColors.Accent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Widget Lab",
                            style = ObsidianTypography.brandWordmark,
                            color = ObsidianColors.PrimaryText,
                        )
                        Text(
                            text = "${allWidgets.size} تصميم · ${state.boundAppWidgetsCount} على الشاشة",
                            style = ObsidianTypography.caption,
                            color = ObsidianColors.SecondaryText,
                        )
                    }

                    ObsidianIconButton(
                        icon = Icons.Outlined.BugReport,
                        contentDescription = "التشخيص والأداء",
                        onClick = onOpenDiagnostics,
                        contained = true,
                        modifier = Modifier.testTag("topbar_diagnostics_button"),
                    )
                    ObsidianIconButton(
                        icon = Icons.Outlined.Settings,
                        contentDescription = "الإعدادات",
                        onClick = onOpenSettings,
                        contained = true,
                        modifier = Modifier.testTag("topbar_settings_button"),
                    )
                }
            }

            // 2. Compact Status Bar (GitHub Live + New Import CTA)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = { showGithubDialog = true },
                        shape = ObsidianShapes.chip,
                        color = ObsidianColors.PrimarySurface,
                        border = BorderStroke(
                            1.dp,
                            if (state.settings.githubUser.isNotBlank()) ObsidianColors.SuccessBorder else ObsidianColors.Divider,
                        ),
                        modifier = Modifier.testTag("github_status_pill"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = ObsidianSpacing.sm, vertical = ObsidianSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
                        ) {
                            if (state.isFetchingGithub) {
                                ObsidianProgressIndicator(circular = true, modifier = Modifier.size(14.dp))
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (state.settings.githubUser.isNotBlank()) ObsidianColors.Success
                                            else ObsidianColors.MutedText,
                                        ),
                                )
                            }
                            val streak = state.githubData?.streak?.current
                            val label = when {
                                state.settings.githubUser.isBlank() -> "ربط GitHub"
                                streak != null -> "@${state.settings.githubUser} · ${streak}d"
                                else -> "@${state.settings.githubUser}"
                            }
                            Text(
                                text = label,
                                style = ObsidianTypography.monoMetric,
                                color = ObsidianColors.PrimaryText,
                            )
                        }
                    }

                    ObsidianSecondaryButton(
                        text = "استيراد",
                        leadingIcon = Icons.Filled.Add,
                        onClick = onNavigateToImport,
                        modifier = Modifier.testTag("studio_quick_import_button"),
                    )
                }
            }

            // 3. Integrated Search + Organized Filters
            if (allWidgets.isNotEmpty() || searchQuery.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs)) {
                        ObsidianSearchField(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "ابحث بالاسم أو المقاس (مثال: 4x2)...",
                            fieldModifier = Modifier.testTag("studio_search_input"),
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            items(StudioFilter.entries) { filter ->
                                ObsidianFilterChip(
                                    label = filter.label,
                                    selected = activeFilter == filter,
                                    onClick = { activeFilter = filter },
                                    modifier = Modifier.testTag("filter_${filter.name.lowercase()}"),
                                )
                            }
                        }
                    }
                }
            }

            // 4. Optional Live Animated Stage for Active Selected Widget
            if (selectedWidget != null) {
                item {
                    Surface(
                        shape = ObsidianShapes.card,
                        color = ObsidianColors.PrimarySurface,
                        border = BorderStroke(1.dp, ObsidianColors.Divider),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(ObsidianSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
                                ) {
                                    ObsidianStatusBadge(
                                        text = "معاينة نشطة",
                                        tone = BadgeTone.ACCENT,
                                    )
                                    Text(
                                        text = selectedWidget.displayName,
                                        style = ObsidianTypography.label,
                                        color = ObsidianColors.PrimaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                ObsidianSecondaryButton(
                                    text = if (showLiveStage) "إخفاء المسرح" else "معاينة حية",
                                    selected = showLiveStage,
                                    onClick = { showLiveStage = !showLiveStage },
                                    modifier = Modifier.testTag("studio_toggle_live_stage"),
                                )
                            }

                            AnimatedVisibility(
                                visible = showLiveStage,
                                enter = fadeIn(ObsidianMotion.stateSpec()) + expandVertically(ObsidianMotion.expandSpec()),
                                exit = fadeOut(ObsidianMotion.stateSpec()) + shrinkVertically(ObsidianMotion.expandSpec()),
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm)) {
                                    WallpaperPreviewStage(
                                        spec = selectedWidget.spec,
                                        overrides = selectedWidget.overrides,
                                        runtimeData = state.runtimeData,
                                        maxFrames = minOf(state.settings.maxFrames + 20, 48),
                                        backdrop = backdrop,
                                        onBackdropChange = { backdrop = it },
                                        isPlaying = showLiveStage,
                                        compactPadding = true,
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                                    ) {
                                        ObsidianSecondaryButton(
                                            text = "تخصيص",
                                            leadingIcon = Icons.Filled.Tune,
                                            onClick = { onEdit(selectedWidget) },
                                            modifier = Modifier.weight(1f),
                                        )
                                        ObsidianPrimaryButton(
                                            text = "تثبيت للشاشة",
                                            leadingIcon = Icons.Filled.PushPin,
                                            onClick = { onPinToHome(selectedWidget) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Library Content States
            when {
                state.isLibraryLoading -> {
                    item {
                        ObsidianLoadingSkeleton(cardCount = 3)
                    }
                }

                state.libraryError != null -> {
                    item {
                        ObsidianErrorState(
                            title = "تعذر تحميل مكتبة الودجات",
                            description = state.libraryError,
                            retryLabel = "إعادة المحاولة",
                            onRetry = onRetryLoad,
                        )
                    }
                }

                allWidgets.isEmpty() -> {
                    item {
                        ObsidianEmptyState(
                            icon = Icons.Outlined.Widgets,
                            title = "الاستوديو فارغ حالياً",
                            description = "استورد ملف .widget.json أو صمّم ودجت جديد من المصمم الذكي لتعديله وتثبيته على شاشتك.",
                            actionLabel = "استيراد أول ودجت",
                            onAction = onNavigateToImport,
                        )
                    }
                }

                filteredWidgets.isEmpty() -> {
                    item {
                        ObsidianEmptyState(
                            icon = Icons.Filled.SearchOff,
                            title = "لا توجد نتائج مطابقة",
                            description = "جرّب البحث باسم مختلف أو إعادة تعيين الفلتر النشط.",
                            actionLabel = "إعادة تعيين البحث",
                            onAction = {
                                searchQuery = ""
                                activeFilter = StudioFilter.ALL
                            },
                        )
                    }
                }

                else -> {
                    val rows = filteredWidgets.chunked(columns)
                    items(rows, key = { chunk -> chunk.joinToString("_") { it.id } }) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                        ) {
                            rowItems.forEach { item ->
                                val isSelected = selectedWidget?.id == item.id
                                val isPinned = item.id in state.boundWidgetIds
                                StudioWidgetGridCard(
                                    widget = item,
                                    state = state,
                                    isSelected = isSelected,
                                    isPinned = isPinned,
                                    onSelect = { selectedWidgetId = item.id },
                                    onEdit = { onEdit(item) },
                                    onPinToHome = { onPinToHome(item) },
                                    onDuplicate = { onDuplicate(item) },
                                    onRename = { renameTarget = item },
                                    onExport = { onExport(item) },
                                    onDelete = { deleteTarget = item },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (rowItems.size < columns) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGithubDialog) {
        GithubAccountDialog(
            state = state,
            onDismiss = { showGithubDialog = false },
            onSubmit = { onRefreshGithub(it) },
        )
    }

    renameTarget?.let { target ->
        RenameWidgetDialog(
            target = target,
            onDismiss = { renameTarget = null },
            onConfirm = { onRename(target, it) },
        )
    }

    deleteTarget?.let { target ->
        DeleteWidgetDialog(
            target = target,
            onDismiss = { deleteTarget = null },
            onConfirm = { onDelete(target) },
        )
    }
}

@Composable
private fun StudioWidgetGridCard(
    widget: ImportedWidget,
    state: MainUiState,
    isSelected: Boolean,
    isPinned: Boolean,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onPinToHome: () -> Unit,
    onDuplicate: () -> Unit,
    onRename: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = if (isSelected) ObsidianColors.AccentBorder else ObsidianColors.Divider,
        animationSpec = ObsidianMotion.stateSpec(),
        label = "card_border",
    )
    val surfaceColor by animateColorAsState(
        targetValue = if (isSelected) ObsidianColors.SecondarySurface else ObsidianColors.PrimarySurface,
        animationSpec = ObsidianMotion.stateSpec(),
        label = "card_bg",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(ObsidianShapes.card)
            .clickable(onClick = onSelect)
            .testTag("widget_card_${widget.id}"),
        shape = ObsidianShapes.card,
        color = surfaceColor,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ObsidianSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
        ) {
            // Live rendered widget preview thumbnail
            Box(modifier = Modifier.fillMaxWidth()) {
                WidgetThumbnailPreview(
                    spec = widget.spec,
                    overrides = widget.overrides,
                    runtimeData = state.runtimeData,
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(ObsidianSpacing.xs),
                    horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xxs),
                ) {
                    ObsidianStatusBadge(
                        text = "${widget.meta.cols}×${widget.meta.rows}",
                        monospace = true,
                    )
                    if (isPinned) {
                        ObsidianStatusBadge(
                            text = "مثبّت",
                            tone = BadgeTone.SUCCESS,
                        )
                    }
                }
            }

            // Title + meta + context menu trigger
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = widget.displayName,
                        style = ObsidianTypography.titleCompact.copy(fontWeight = FontWeight.SemiBold),
                        color = ObsidianColors.PrimaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${widget.meta.layerCount} طبقات · ${widget.meta.paramCount} متغير",
                        style = ObsidianTypography.micro,
                        color = ObsidianColors.MutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box {
                    ObsidianIconButton(
                        icon = Icons.Filled.MoreVert,
                        contentDescription = "خيارات ${widget.displayName}",
                        onClick = { menuExpanded = true },
                        modifier = Modifier.testTag("widget_more_${widget.id}"),
                    )
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.background(ObsidianColors.ElevatedSurface),
                    ) {
                        DropdownMenuItem(
                            text = { Text("تعديل التصميم", style = ObsidianTypography.body, color = ObsidianColors.PrimaryText) },
                            leadingIcon = { Icon(Icons.Filled.Tune, null, tint = ObsidianColors.Accent) },
                            onClick = { menuExpanded = false; onEdit() },
                        )
                        DropdownMenuItem(
                            text = { Text("تثبيت على الشاشة", style = ObsidianTypography.body, color = ObsidianColors.PrimaryText) },
                            leadingIcon = { Icon(Icons.Filled.PushPin, null, tint = ObsidianColors.SecondaryText) },
                            onClick = { menuExpanded = false; onPinToHome() },
                        )
                        DropdownMenuItem(
                            text = { Text("إعادة تسمية", style = ObsidianTypography.body, color = ObsidianColors.PrimaryText) },
                            leadingIcon = { Icon(Icons.Outlined.DriveFileRenameOutline, null, tint = ObsidianColors.SecondaryText) },
                            onClick = { menuExpanded = false; onRename() },
                        )
                        DropdownMenuItem(
                            text = { Text("تكرار", style = ObsidianTypography.body, color = ObsidianColors.PrimaryText) },
                            leadingIcon = { Icon(Icons.Outlined.ContentCopy, null, tint = ObsidianColors.SecondaryText) },
                            onClick = { menuExpanded = false; onDuplicate() },
                        )
                        DropdownMenuItem(
                            text = { Text("تصدير JSON", style = ObsidianTypography.body, color = ObsidianColors.PrimaryText) },
                            leadingIcon = { Icon(Icons.Outlined.FileUpload, null, tint = ObsidianColors.SecondaryText) },
                            onClick = { menuExpanded = false; onExport() },
                        )
                        DropdownMenuItem(
                            text = { Text("حذف", style = ObsidianTypography.body, color = ObsidianColors.Error) },
                            leadingIcon = { Icon(Icons.Filled.Delete, null, tint = ObsidianColors.Error) },
                            onClick = { menuExpanded = false; onDelete() },
                        )
                    }
                }
            }

            // Two concise studio actions (Edit + Pin to Home)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
            ) {
                ObsidianSecondaryButton(
                    text = "تخصيص",
                    leadingIcon = Icons.Filled.Tune,
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("edit_widget_${widget.id}"),
                )
                if (isSelected) {
                    ObsidianPrimaryButton(
                        text = "تثبيت",
                        leadingIcon = Icons.Filled.PushPin,
                        onClick = onPinToHome,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pin_widget_${widget.id}"),
                    )
                } else {
                    ObsidianSecondaryButton(
                        text = "تثبيت",
                        leadingIcon = Icons.Filled.PushPin,
                        onClick = onPinToHome,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pin_widget_${widget.id}"),
                    )
                }
            }
        }
    }
}
