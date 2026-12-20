package com.example

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.DesignServices
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.DesignServices
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ThemeMode
import com.example.ui.WidgetLabViewModel
import com.example.ui.screens.DiagnosticsScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.ImportScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PromptScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.WidgetLabTheme
import com.example.ui.theme.isThemeDark

private enum class LabTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    STUDIO("الاستوديو", Icons.Filled.Widgets, Icons.Outlined.Widgets, "tab_library"),
    IMPORT("استيراد", Icons.Filled.AddCircle, Icons.Outlined.AddCircleOutline, "tab_import"),
    PROMPT("المصمم", Icons.Filled.DesignServices, Icons.Outlined.DesignServices, "tab_prompt"),
}

private enum class SecondaryRoute {
    NONE,
    DIAGNOSTICS,
    SETTINGS,
}

class MainActivity : ComponentActivity() {
    private val viewModel: WidgetLabViewModel by viewModels()
    private var incomingShareSignal = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleShareIntent(intent)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val dark = isThemeDark(state.settings.themeMode)

            LaunchedEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = if (dark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (dark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                )
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WidgetLabTheme(
                    themeMode = state.settings.themeMode,
                    useDynamicColor = state.settings.useDynamicColor,
                ) {
                    WidgetLabRoot(
                        viewModel = viewModel,
                        isDarkTheme = dark,
                        jumpToImport = incomingShareSignal.value,
                        onJumpHandled = { incomingShareSignal.value = false },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShareIntent(intent)
    }

    private fun handleShareIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND) {
            val shared = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!shared.isNullOrBlank()) {
                viewModel.receiveSharedText(shared)
                incomingShareSignal.value = true
            }
        }
    }
}

@Composable
private fun WidgetLabRoot(
    viewModel: WidgetLabViewModel,
    isDarkTheme: Boolean,
    jumpToImport: Boolean,
    onJumpHandled: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var activeTab by rememberSaveable { mutableStateOf(LabTab.STUDIO) }
    var secondaryRoute by rememberSaveable { mutableStateOf(SecondaryRoute.NONE) }
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboard = LocalClipboardManager.current

    val openFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.loadFromUri(uri)
        }
    }

    val exportFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val pending = state.pendingExportContent
        if (uri != null && pending != null) {
            val context = viewModel.getApplication<WidgetLabApp>()
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(pending.second.toByteArray(Charsets.UTF_8))
                }
                viewModel.showMessage("تم تصدير ${pending.first} بنجاح.")
            } catch (e: Exception) {
                viewModel.showMessage("فشل التصدير: ${e.message}")
            }
        }
        viewModel.consumePendingExport()
    }

    LaunchedEffect(jumpToImport) {
        if (jumpToImport) {
            secondaryRoute = SecondaryRoute.NONE
            activeTab = LabTab.IMPORT
            onJumpHandled()
        }
    }

    LaunchedEffect(state.pendingExportContent) {
        val pending = state.pendingExportContent
        if (pending != null) {
            exportFileLauncher.launch(pending.first)
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    val editingWidget = state.editingWidgetId?.let { id ->
        state.widgets.firstOrNull { it.id == id }
    }

    val showChromeNav = editingWidget == null && secondaryRoute == SecondaryRoute.NONE

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail && showChromeNav) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        LabTab.entries.forEach { tab ->
                            val selected = tab == activeTab
                            val iconScale by animateFloatAsState(
                                targetValue = if (selected) 1.14f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "nav_icon_scale",
                            )
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        },
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail && showChromeNav) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        LabTab.entries.forEach { tab ->
                            val selected = tab == activeTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    val navKey = when {
                        editingWidget != null -> "editor_${editingWidget.id}"
                        secondaryRoute == SecondaryRoute.DIAGNOSTICS -> "diag"
                        secondaryRoute == SecondaryRoute.SETTINGS -> "settings"
                        else -> "tab_${activeTab.name}"
                    }

                    AnimatedContent(
                        targetState = navKey,
                        transitionSpec = {
                            fadeIn(spring(stiffness = Spring.StiffnessMediumLow))
                                .togetherWith(fadeOut(spring(stiffness = Spring.StiffnessMedium)))
                        },
                        label = "root_navigation_transition",
                    ) { target ->
                        when {
                            target.startsWith("editor_") && editingWidget != null -> EditorScreen(
                                widget = editingWidget,
                                state = state,
                                onBack = { viewModel.closeEditor() },
                                onSave = { overrides ->
                                    viewModel.saveWidgetOverrides(editingWidget.id, overrides)
                                    viewModel.closeEditor()
                                },
                                onExport = { viewModel.requestExportWidget(it) },
                            )

                            target == "diag" -> DiagnosticsScreen(
                                state = state,
                                onBack = { secondaryRoute = SecondaryRoute.NONE },
                                onRunBenchmark = { viewModel.runRenderBenchmark() },
                                onCopyReport = {
                                    val report = viewModel.buildDiagnosticReport()
                                    clipboard.setText(AnnotatedString(report))
                                    viewModel.showMessage("تم نسخ تقرير التشخيص الكامل.")
                                },
                                onClearLogs = { viewModel.clearLogs() },
                            )

                            target == "settings" -> SettingsScreen(
                                state = state,
                                onBack = { secondaryRoute = SecondaryRoute.NONE },
                                onSaveSettings = { viewModel.saveSettings(it) },
                                onTestFetchGithub = { user -> viewModel.fetchGithubNow(user) },
                                onClearCache = { viewModel.clearFrameCache() },
                            )

                            activeTab == LabTab.STUDIO -> LibraryScreen(
                                state = state,
                                isDarkTheme = isDarkTheme,
                                onToggleTheme = {
                                    val nextMode = if (isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK
                                    viewModel.saveSettings(state.settings.copy(themeMode = nextMode))
                                },
                                onEdit = { viewModel.openEditor(it.id) },
                                onPinToHome = { viewModel.pinWidgetToHome(it) },
                                onDuplicate = { viewModel.duplicateWidget(it.id) },
                                onRename = { w, name -> viewModel.renameWidget(w.id, name) },
                                onExport = { viewModel.requestExportWidget(it) },
                                onDelete = { viewModel.deleteWidget(it.id) },
                                onRefreshGithub = { userOverride -> viewModel.fetchGithubNow(userOverride) },
                                onNavigateToImport = { activeTab = LabTab.IMPORT },
                                onOpenSettings = { secondaryRoute = SecondaryRoute.SETTINGS },
                                onOpenDiagnostics = { secondaryRoute = SecondaryRoute.DIAGNOSTICS },
                            )

                            activeTab == LabTab.IMPORT -> ImportScreen(
                                state = state,
                                onPickFile = {
                                    openFileLauncher.launch(arrayOf("application/json", "application/zip", "text/plain", "*/*"))
                                },
                                onDraftChange = { viewModel.updateImportDraft(it) },
                                onValidate = { viewModel.validateDraft() },
                                onSave = {
                                    if (viewModel.saveValidatedDraft()) {
                                        activeTab = LabTab.STUDIO
                                    }
                                },
                                onCopyFixErrors = {
                                    val prompt = viewModel.buildFixErrorsPrompt()
                                    clipboard.setText(AnnotatedString(prompt))
                                    viewModel.showMessage("تم نسخ الأخطاء مع الكود للموديل.")
                                },
                                onNavigateToPrompt = { activeTab = LabTab.PROMPT },
                                onShowMessage = { viewModel.showMessage(it) },
                            )

                            else -> PromptScreen(
                                state = state,
                                onLoadExample = { json ->
                                    viewModel.loadExampleIntoImport(json)
                                    activeTab = LabTab.IMPORT
                                },
                                onShowMessage = { viewModel.showMessage(it) },
                            )
                        }
                    }
                }
            }
        }
    }
}
