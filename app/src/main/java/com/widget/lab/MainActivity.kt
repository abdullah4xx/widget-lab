package com.widget.lab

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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.widget.lab.ui.WidgetLabViewModel
import com.widget.lab.ui.design.colors.ObsidianColors
import com.widget.lab.ui.design.components.ObsidianSnackbarHost
import com.widget.lab.ui.design.motion.ObsidianMotion
import com.widget.lab.ui.navigation.LabTab
import com.widget.lab.ui.navigation.ObsidianBottomBar
import com.widget.lab.ui.navigation.ObsidianSideRail
import com.widget.lab.ui.navigation.SecondaryRoute
import com.widget.lab.ui.screens.DiagnosticsScreen
import com.widget.lab.ui.screens.EditorScreen
import com.widget.lab.ui.screens.ImportScreen
import com.widget.lab.ui.screens.LibraryScreen
import com.widget.lab.ui.screens.PromptScreen
import com.widget.lab.ui.screens.SettingsScreen
import com.widget.lab.ui.theme.WidgetLabTheme

class MainActivity : ComponentActivity() {
    private val viewModel: WidgetLabViewModel by viewModels()
    private var incomingShareSignal = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        handleShareIntent(intent)

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WidgetLabTheme {
                    WidgetLabRoot(
                        viewModel = viewModel,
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
            .background(ObsidianColors.MainBackground),
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { ObsidianSnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail && showChromeNav) {
                    ObsidianBottomBar(
                        activeTab = activeTab,
                        onSelectTab = { activeTab = it },
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail && showChromeNav) {
                    ObsidianSideRail(
                        activeTab = activeTab,
                        onSelectTab = { activeTab = it },
                    )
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
                        transitionSpec = { ObsidianMotion.screenTransition() },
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
                                onPinToHome = { viewModel.pinWidgetToHome(it) },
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
                                onOpenDiagnostics = { secondaryRoute = SecondaryRoute.DIAGNOSTICS },
                            )

                            activeTab == LabTab.STUDIO -> LibraryScreen(
                                state = state,
                                onEdit = { viewModel.openEditor(it.id) },
                                onPinToHome = { viewModel.pinWidgetToHome(it) },
                                onDuplicate = { viewModel.duplicateWidget(it.id) },
                                onRename = { w, name -> viewModel.renameWidget(w.id, name) },
                                onExport = { viewModel.requestExportWidget(it) },
                                onDelete = { viewModel.deleteWidget(it.id) },
                                onRefreshGithub = { userOverride -> viewModel.fetchGithubNow(userOverride) },
                                onRetryLoad = { viewModel.reloadLibrary() },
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
                                onFormatJson = { viewModel.formatImportJson() },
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
