package com.widget.lab.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.widget.lab.WidgetLabApp
import com.widget.lab.data.AppSettings
import com.widget.lab.data.DiagnosticLogEntry
import com.widget.lab.data.ImportedWidget
import com.widget.lab.engine.DeviceMetrics
import com.widget.lab.engine.EngineLimits
import com.widget.lab.engine.ExpressionResolver
import com.widget.lab.engine.FrameBudget
import com.widget.lab.engine.GithubContributionsParser
import com.widget.lab.engine.GithubData
import com.widget.lab.engine.PromptBuilder
import com.widget.lab.engine.SpecValidator
import com.widget.lab.engine.ValidationIssue
import com.widget.lab.engine.ValidationResult
import com.widget.lab.engine.WidgetPackReader
import com.widget.lab.engine.WidgetRuntimeData
import com.widget.lab.net.GithubFetcher
import com.widget.lab.widget.WidgetFrameUpdater
import com.widget.lab.work.WidgetRefreshJobService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class BenchmarkResult(
    val widgetName: String,
    val widthPx: Int,
    val heightPx: Int,
    val framesRendered: Int,
    val totalMs: Long,
    val avgMsPerFrame: Float,
    val bytesPerFrame: Long,
    val passesN2Target: Boolean,
)

data class MainUiState(
    val widgets: List<ImportedWidget> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val runtimeData: WidgetRuntimeData = WidgetRuntimeData(),
    val githubData: GithubData? = null,
    val isFetchingGithub: Boolean = false,
    val lastFetchSummary: String = "لم يتم الجلب بعد",
    val lastFetchMs: Long = 0L,
    val importDraftJson: String = "",
    val importPackAssets: Map<String, ByteArray> = emptyMap(),
    val importPackFileName: String? = null,
    val validationResult: ValidationResult? = null,
    val deviceMetrics: DeviceMetrics? = null,
    val logs: List<DiagnosticLogEntry> = emptyList(),
    val frameCacheBytes: Long = 0L,
    val boundAppWidgetsCount: Int = 0,
    val benchmarkResult: BenchmarkResult? = null,
    val isBenchmarking: Boolean = false,
    val snackbarMessage: String? = null,
    val editingWidgetId: String? = null,
    val pendingExportContent: Pair<String, String>? = null, // (fileName, jsonContent)
    val boundWidgetIds: Set<String> = emptySet(),
    val isLibraryLoading: Boolean = false,
    val libraryError: String? = null,
)

class WidgetLabViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as WidgetLabApp
    private val repo = app.repository

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        refreshAllState()
    }

    fun refreshAllState() {
        try {
            val settings = repo.loadSettings()
            val widgets = repo.loadAllWidgets()
            val runtime = repo.buildRuntimeData()
            val (fetchSummary, fetchMs) = repo.getLastFetchSummary()
            val boundMap = repo.getAllBoundAppWidgetIds()
            _uiState.update {
                it.copy(
                    widgets = widgets,
                    settings = settings,
                    runtimeData = runtime,
                    githubData = runtime.github,
                    lastFetchSummary = fetchSummary,
                    lastFetchMs = fetchMs,
                    deviceMetrics = repo.collectDeviceMetrics(),
                    logs = repo.loadLogs(),
                    frameCacheBytes = repo.getFrameCacheBytes(),
                    boundAppWidgetsCount = boundMap.size,
                    boundWidgetIds = boundMap.values.toSet(),
                    isLibraryLoading = false,
                    libraryError = null,
                )
            }
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    isLibraryLoading = false,
                    libraryError = e.message ?: "تعذر تحميل مكتبة الودجات.",
                )
            }
        }
    }

    fun reloadLibrary() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLibraryLoading = true, libraryError = null) }
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val widgets = repo.loadAllWidgets()
                    val boundMap = repo.getAllBoundAppWidgetIds()
                    widgets to boundMap
                }
            }
            result.onSuccess { (widgets, boundMap) ->
                _uiState.update {
                    it.copy(
                        widgets = widgets,
                        boundAppWidgetsCount = boundMap.size,
                        boundWidgetIds = boundMap.values.toSet(),
                        isLibraryLoading = false,
                        libraryError = null,
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLibraryLoading = false,
                        libraryError = err.message ?: "تعذر قراءة ملفات الاستوديو.",
                    )
                }
            }
        }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun consumePendingExport() {
        _uiState.update { it.copy(pendingExportContent = null) }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun openEditor(widgetId: String) {
        _uiState.update { it.copy(editingWidgetId = widgetId) }
    }

    fun closeEditor() {
        _uiState.update { it.copy(editingWidgetId = null) }
    }

    // ---- Import & Validation ----

    fun updateImportDraft(json: String) {
        _uiState.update {
            it.copy(
                importDraftJson = json,
                importPackAssets = emptyMap(),
                importPackFileName = null,
                validationResult = null,
            )
        }
    }

    fun receiveSharedText(text: String) {
        // Extract JSON block if user shared a full AI reply containing ```json ... ```
        val extracted = extractJsonBlock(text)
        _uiState.update {
            it.copy(
                importDraftJson = extracted,
                importPackAssets = emptyMap(),
                importPackFileName = null,
                validationResult = SpecValidator.validate(extracted, null, it.settings.maxFrames),
                snackbarMessage = "تم استلام نص مشارَك وفحصه.",
            )
        }
    }

    private fun extractJsonBlock(raw: String): String {
        val fenced = Regex("```(?:json)?\\s*(\\{[\\s\\S]*\\})\\s*```", RegexOption.IGNORE_CASE).find(raw)
        return fenced?.groupValues?.get(1)?.trim() ?: raw.trim()
    }

    fun loadFromUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                try {
                    val mime = app.contentResolver.getType(uri).orEmpty()
                    val name = uri.lastPathSegment.orEmpty().lowercase()
                    val bytes = app.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: return@withContext Result.failure<Pair<String, Map<String, ByteArray>>>(IllegalStateException("تعذر فتح الملف"))

                    val isZip = mime.contains("zip") || name.endsWith(".widgetpack") || name.endsWith(".zip") ||
                        (bytes.size >= 2 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte())

                    if (isZip) {
                        when (val pack = WidgetPackReader.read(bytes)) {
                            is WidgetPackReader.ReadResult.Success -> {
                                Result.success(pack.contents.specJson to pack.contents.assets)
                            }
                            is WidgetPackReader.ReadResult.Failure -> {
                                return@withContext Result.failure(PackValidationException(pack.errors))
                            }
                        }
                    } else {
                        if (bytes.size > EngineLimits.MAX_JSON_BYTES) {
                            return@withContext Result.failure(
                                IllegalStateException("حجم الملف يتجاوز 512 كيلوبايت.")
                            )
                        }
                        Result.success(bytes.toString(Charsets.UTF_8) to emptyMap())
                    }
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }

            result.onSuccess { (specJson, assets) ->
                val assetNames = if (assets.isNotEmpty()) assets.keys else null
                val validation = SpecValidator.validate(specJson, assetNames, _uiState.value.settings.maxFrames)
                _uiState.update {
                    it.copy(
                        importDraftJson = specJson,
                        importPackAssets = assets,
                        importPackFileName = if (assets.isNotEmpty()) "widgetpack (${assets.size} ملف)" else uri.lastPathSegment,
                        validationResult = validation,
                    )
                }
            }.onFailure { err ->
                val issues = if (err is PackValidationException) {
                    err.issues
                } else {
                    listOf(ValidationIssue("/", "read_error", err.message ?: "تعذر قراءة الملف."))
                }
                repo.appendLog("WARN", "فشل قراءة ملف الاستيراد: ${issues.firstOrNull()?.message}")
                _uiState.update {
                    it.copy(
                        validationResult = ValidationResult(ok = false, errors = issues, warnings = emptyList()),
                        logs = repo.loadLogs(),
                    )
                }
            }
        }
    }

    fun validateDraft() {
        val state = _uiState.value
        val cleaned = extractJsonBlock(state.importDraftJson)
        val assetNames = if (state.importPackAssets.isNotEmpty()) state.importPackAssets.keys else null
        val result = SpecValidator.validate(cleaned, assetNames, state.settings.maxFrames)
        _uiState.update {
            it.copy(
                importDraftJson = cleaned,
                validationResult = result,
            )
        }
    }

    fun saveValidatedDraft(): Boolean {
        val state = _uiState.value
        val cleaned = extractJsonBlock(state.importDraftJson)
        val assetNames = if (state.importPackAssets.isNotEmpty()) state.importPackAssets.keys else null
        val result = SpecValidator.validate(cleaned, assetNames, state.settings.maxFrames)
        if (!result.ok) {
            _uiState.update { it.copy(validationResult = result) }
            return false
        }
        val imported = repo.importWidget(cleaned, assets = state.importPackAssets)
        if (imported == null) {
            showMessage("تعذر حفظ ملف الودجت.")
            return false
        }
        _uiState.update {
            it.copy(
                widgets = repo.loadAllWidgets(),
                importDraftJson = "",
                importPackAssets = emptyMap(),
                importPackFileName = null,
                validationResult = null,
                logs = repo.loadLogs(),
                snackbarMessage = "تم حفظ \"${imported.displayName}\" بنجاح!",
            )
        }
        return true
    }

    fun loadExampleIntoImport(json: String) {
        _uiState.update {
            it.copy(
                importDraftJson = json,
                importPackAssets = emptyMap(),
                importPackFileName = null,
                validationResult = SpecValidator.validate(json, null, it.settings.maxFrames),
            )
        }
    }

    fun buildFixErrorsPrompt(): String {
        val state = _uiState.value
        val errors = state.validationResult?.errors.orEmpty()
        return PromptBuilder.buildFixErrorsPrompt(errors, state.importDraftJson)
    }

    fun formatImportJson() {
        val cleaned = extractJsonBlock(_uiState.value.importDraftJson)
        if (cleaned.isBlank()) {
            showMessage("أدخل كود JSON أولاً للتنسيق.")
            return
        }
        try {
            val pretty = org.json.JSONObject(cleaned).toString(2)
            _uiState.update {
                it.copy(
                    importDraftJson = pretty,
                    validationResult = SpecValidator.validate(
                        pretty,
                        it.importPackAssets.keys.takeIf { keys -> keys.isNotEmpty() },
                        it.settings.maxFrames,
                    ),
                )
            }
            showMessage("تم تنسيق الكود بنجاح.")
        } catch (_: Exception) {
            showMessage("الكود يحتوي على خطأ في بنية JSON ولا يمكن تنسيقه تلقائياً.")
        }
    }

    // ---- Library Actions ----

    fun saveWidgetOverrides(widgetId: String, overrides: Map<String, Any>) {
        val updated = repo.updateWidgetOverrides(widgetId, overrides) ?: return
        viewModelScope.launch(Dispatchers.IO) {
            WidgetFrameUpdater.updateWidgetsBoundToSpec(app, widgetId)
        }
        _uiState.update {
            it.copy(
                widgets = repo.loadAllWidgets(),
                logs = repo.loadLogs(),
                snackbarMessage = "تم حفظ \"${updated.displayName}\" وتحديث ودجت الشاشة الرئيسية.",
            )
        }
    }

    fun renameWidget(widgetId: String, newName: String) {
        if (repo.renameWidget(widgetId, newName) != null) {
            _uiState.update {
                it.copy(
                    widgets = repo.loadAllWidgets(),
                    logs = repo.loadLogs(),
                    snackbarMessage = "تم تغيير الاسم بنجاح.",
                )
            }
        }
    }

    fun duplicateWidget(widgetId: String) {
        val copy = repo.duplicateWidget(widgetId) ?: return
        _uiState.update {
            it.copy(
                widgets = repo.loadAllWidgets(),
                logs = repo.loadLogs(),
                snackbarMessage = "تم إنشاء نسخة: ${copy.displayName}",
            )
        }
    }

    fun deleteWidget(widgetId: String) {
        repo.deleteWidget(widgetId)
        val boundMap = repo.getAllBoundAppWidgetIds()
        _uiState.update {
            it.copy(
                widgets = repo.loadAllWidgets(),
                logs = repo.loadLogs(),
                frameCacheBytes = repo.getFrameCacheBytes(),
                boundAppWidgetsCount = boundMap.size,
                boundWidgetIds = boundMap.values.toSet(),
                snackbarMessage = "تم حذف الودجت.",
            )
        }
    }

    fun requestExportWidget(widget: ImportedWidget) {
        val customized = ExpressionResolver.exportWithOverrides(widget.specJson, widget.overrides)
        val safeName = widget.displayName.replace(Regex("[^a-zA-Z0-9\\u0600-\\u06FF_-]"), "_").take(32)
        _uiState.update { it.copy(pendingExportContent = "${safeName}.widget.json" to customized) }
    }

    fun pinWidgetToHome(widget: ImportedWidget) {
        val supported = WidgetFrameUpdater.requestPinWidget(app, widget)
        if (supported) {
            showMessage("اتبع نافذة النظام لإضافة \"${widget.displayName}\" للشاشة الرئيسية.")
        } else {
            showMessage("اللانشر لا يدعم التثبيت المباشر — أضف Widget Lab من منتقي الودجات.")
        }
    }

    // ---- GitHub Live Data ----

    fun fetchGithubNow(usernameOverride: String? = null) {
        val user = (usernameOverride ?: _uiState.value.settings.githubUser).trim()
        if (!GithubContributionsParser.isValidUsername(user)) {
            showMessage("اكتب اسم حساب GitHub صحيح أولاً (حروف إنجليزية وأرقام وشرطة).")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isFetchingGithub = true) }
            when (val res = GithubFetcher.fetchContributions(user)) {
                is GithubFetcher.FetchResult.Success -> {
                    repo.saveGithubCache(res.data)
                    val updatedSettings = _uiState.value.settings.copy(githubUser = user)
                    repo.saveSettings(updatedSettings)
                    withContext(Dispatchers.IO) {
                        WidgetFrameUpdater.updateAllActiveWidgets(app)
                    }
                    val (summary, ms) = repo.getLastFetchSummary()
                    _uiState.update {
                        it.copy(
                            isFetchingGithub = false,
                            settings = updatedSettings,
                            githubData = res.data,
                            runtimeData = repo.buildRuntimeData(),
                            lastFetchSummary = summary,
                            lastFetchMs = ms,
                            logs = repo.loadLogs(),
                            snackbarMessage = "تم تحديث @${res.data.user}: ستريك ${res.data.streak.current} يوم (${res.data.total} مساهمة)",
                        )
                    }
                }
                is GithubFetcher.FetchResult.Failure -> {
                    repo.recordFetchFailure(res.message)
                    // Keep last cached data marked stale per Section 8.7
                    val staleCached = repo.loadGithubCache(user)?.copy(stale = true)
                    val (summary, ms) = repo.getLastFetchSummary()
                    _uiState.update {
                        it.copy(
                            isFetchingGithub = false,
                            githubData = staleCached ?: it.githubData,
                            lastFetchSummary = summary,
                            lastFetchMs = ms,
                            logs = repo.loadLogs(),
                            snackbarMessage = res.message,
                        )
                    }
                }
            }
        }
    }

    // ---- Settings & Maintenance ----

    fun saveSettings(newSettings: AppSettings) {
        repo.saveSettings(newSettings)
        WidgetRefreshJobService.schedule(app, newSettings.refreshIntervalMin)
        viewModelScope.launch(Dispatchers.IO) {
            WidgetFrameUpdater.updateAllActiveWidgets(app)
        }
        _uiState.update {
            it.copy(
                settings = newSettings,
                runtimeData = repo.buildRuntimeData(),
                logs = repo.loadLogs(),
                snackbarMessage = "تم حفظ الإعدادات وتحديث جدولة الخلفية.",
            )
        }
    }

    fun clearFrameCache() {
        val freed = repo.clearAllFrameCache()
        _uiState.update {
            it.copy(
                frameCacheBytes = repo.getFrameCacheBytes(),
                logs = repo.loadLogs(),
                snackbarMessage = "تم مسح كاش الإطارات (${freed / 1024} KB).",
            )
        }
    }

    fun clearLogs() {
        repo.clearLogs()
        _uiState.update { it.copy(logs = emptyList(), snackbarMessage = "تم مسح سجل التشخيص.") }
    }

    // ---- Diagnostics Benchmark & Report ----

    fun runRenderBenchmark() {
        val widget = _uiState.value.widgets.firstOrNull() ?: return
        val metrics = _uiState.value.deviceMetrics ?: repo.collectDeviceMetrics()
        val settings = _uiState.value.settings
        val wPx = (widget.spec.canvas.w * settings.resolutionScale * 1.3f).toInt().coerceIn(160, 560)
        val hPx = (widget.spec.canvas.h * settings.resolutionScale * 1.3f).toInt().coerceIn(100, 360)
        val frames = minOf(settings.maxFrames, 16).coerceAtLeast(4)

        viewModelScope.launch {
            _uiState.update { it.copy(isBenchmarking = true) }
            val result = withContext(Dispatchers.Default) {
                val renderer = app.createRenderer()
                val runtime = repo.buildRuntimeData(widget.id)
                val startNs = System.nanoTime()
                for (i in 0 until frames) {
                    val bmp = renderer.renderFrame(widget.spec, widget.overrides, runtime, wPx, hPx, i, frames)
                    bmp.recycle()
                }
                val elapsedMs = (System.nanoTime() - startNs) / 1_000_000L
                val bytesPerFrame = wPx.toLong() * hPx.toLong() * (if (widget.spec.opaque) 2L else 4L)
                BenchmarkResult(
                    widgetName = widget.displayName,
                    widthPx = wPx,
                    heightPx = hPx,
                    framesRendered = frames,
                    totalMs = elapsedMs,
                    avgMsPerFrame = elapsedMs.toFloat() / frames,
                    bytesPerFrame = bytesPerFrame,
                    passesN2Target = elapsedMs < 2000L,
                )
            }
            repo.appendLog(
                "INFO",
                "قياس الأداء (${result.widgetName}): ${result.framesRendered} إطار ${result.widthPx}x${result.heightPx} في ${result.totalMs}ms",
            )
            _uiState.update {
                it.copy(
                    isBenchmarking = false,
                    benchmarkResult = result,
                    logs = repo.loadLogs(),
                )
            }
        }
    }

    fun buildDiagnosticReport(): String {
        val state = _uiState.value
        val m = state.deviceMetrics ?: repo.collectDeviceMetrics()
        val budget4x2 = FrameBudget.calculate(
            screenW = m.screenWidthPx,
            screenH = m.screenHeightPx,
            widgetW = (320 * m.density * state.settings.resolutionScale).toInt(),
            widgetH = (160 * m.density * state.settings.resolutionScale).toInt(),
            safety = state.settings.safetyFactor.toDouble(),
            opaque = true,
        )
        return buildString {
            appendLine("=== Widget Lab Diagnostic Report ===")
            appendLine("engine: ${EngineLimits.ENGINE_VERSION} (spec v${EngineLimits.SUPPORTED_SPEC_VERSION})")
            appendLine("device: ${m.manufacturer} ${m.model} | Android ${m.androidVersion} (SDK ${m.sdkInt})")
            appendLine("os_build: ${m.colorOsHint}")
            appendLine("launcher: ${m.defaultLauncher}")
            appendLine("screen: ${m.screenWidthPx}x${m.screenHeightPx}px | density=${m.density} (${m.densityDpi}dpi)")
            appendLine("abi: ${m.primaryAbi} (${m.supportedAbis.joinToString()})")
            appendLine("settings: maxFrames=${state.settings.maxFrames}, maxFps=${state.settings.maxFps}, resScale=${state.settings.resolutionScale}, safety=${state.settings.safetyFactor}")
            appendLine("budget_4x2_rgb565: frame=${budget4x2.bytesPerFrame / 1024}KB, total=${budget4x2.budgetBytes / 1024}KB, maxFrames=${budget4x2.maxFrames}")
            appendLine("widgets_imported: ${state.widgets.size} | active_on_home: ${state.boundAppWidgetsCount}")
            appendLine("last_github_fetch: ${state.lastFetchSummary} (${repo.formatTimestamp(state.lastFetchMs)})")
            state.benchmarkResult?.let {
                appendLine("benchmark: ${it.framesRendered} frames (${it.widthPx}x${it.heightPx}) in ${it.totalMs}ms (avg ${String.format(java.util.Locale.US, "%.1f", it.avgMsPerFrame)}ms/f)")
            }
            appendLine("\n--- Recent Logs (tag: WidgetLab) ---")
            state.logs.take(15).forEach {
                appendLine("[${repo.formatTimestamp(it.timestampMillis)}] ${it.level}: ${it.message}")
            }
        }
    }

    private class PackValidationException(val issues: List<ValidationIssue>) : Exception()
}
