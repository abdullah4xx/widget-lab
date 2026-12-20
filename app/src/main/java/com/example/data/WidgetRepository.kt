package com.example.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Build
import android.util.Log
import com.example.engine.BuiltInExamples
import com.example.engine.DeviceMetrics
import com.example.engine.ExpressionResolver
import com.example.engine.GithubContributionsParser
import com.example.engine.GithubData
import com.example.engine.SpecValidator
import com.example.engine.WidgetRuntimeData
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Plain JSON file-based repository storing widgets in `filesDir/widgets/<id>/`,
 * GitHub cache in `filesDir/data/`, frames in `cacheDir/frames/`, and settings in SharedPreferences.
 * Matches Section 5.4 & Section 12 (no Room overhead, strictly app-private storage).
 */
class WidgetRepository(private val context: Context) {
    private val logLock = Any()
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val widgetsDir = File(context.filesDir, "widgets").apply { mkdirs() }
    private val dataDir = File(context.filesDir, "data").apply { mkdirs() }
    val framesCacheDir = File(context.cacheDir, "frames").apply { mkdirs() }

    companion object {
        const val LOG_TAG = "WidgetLab"
        private const val PREFS_NAME = "widget_lab_prefs"
        private const val KEY_SEEDED = "seeded_v7"
        private const val KEY_GITHUB_USER = "github_user"
        private const val KEY_REFRESH_MIN = "refresh_interval_min"
        private const val KEY_MAX_FRAMES = "max_frames"
        private const val KEY_MAX_FPS = "max_fps"
        private const val KEY_RES_SCALE = "resolution_scale"
        private const val KEY_SAFETY = "safety_factor"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_DYNAMIC_COLOR = "use_dynamic_color_v2"
        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_LOGS = "diag_logs_json"
        private const val KEY_WIDGET_MAP_PREFIX = "app_widget_map_"
        private const val KEY_LAST_FETCH_STATUS = "last_fetch_status"
        private const val KEY_LAST_FETCH_MS = "last_fetch_ms"
        private const val MAX_LOG_ENTRIES = 60
    }

    fun ensureSeeded() {
        if (prefs.getBoolean(KEY_SEEDED, false) && loadAllWidgets().isNotEmpty()) return
        for (example in BuiltInExamples.ALL) {
            val dir = File(widgetsDir, example.id)
            val existingOverrides = File(dir, "overrides.json").takeIf { it.exists() }
                ?.let { ExpressionResolver.decodeOverrides(it.readText(Charsets.UTF_8)) }
                ?: emptyMap()
            saveWidgetFiles(
                id = example.id,
                displayName = example.titleAr,
                specJson = example.json,
                overrides = existingOverrides,
                assets = emptyMap(),
                isBuiltIn = true,
            )
            clearFramesFor(example.id)
        }
        prefs.edit().putBoolean(KEY_SEEDED, true).apply()
        appendLog("INFO", "تم تحديث وتجهيز ${BuiltInExamples.ALL.size} ودجات احترافية.")
    }

    fun loadAllWidgets(): List<ImportedWidget> {
        val dirs = widgetsDir.listFiles()?.filter { it.isDirectory } ?: return emptyList()
        val settings = loadSettings()
        val list = mutableListOf<ImportedWidget>()
        for (dir in dirs) {
            val widget = readWidgetDir(dir, settings.maxFrames)
            if (widget != null) list.add(widget)
        }
        return list.sortedWith(compareByDescending<ImportedWidget> { it.isBuiltIn }.thenByDescending { it.updatedAtMillis })
    }

    fun loadWidgetById(id: String): ImportedWidget? {
        val dir = File(widgetsDir, sanitizeId(id))
        if (!dir.isDirectory) return null
        return readWidgetDir(dir, loadSettings().maxFrames)
    }

    private fun readWidgetDir(dir: File, maxFramesHint: Int): ImportedWidget? {
        val specFile = File(dir, "spec.json")
        if (!specFile.exists()) return null
        return try {
            val specJson = specFile.readText(Charsets.UTF_8)
            val assetsDir = File(dir, "assets")
            val assetNames = if (assetsDir.isDirectory) {
                assetsDir.walkTopDown().filter { it.isFile }
                    .map { "assets/" + it.relativeTo(assetsDir).path.replace('\\', '/') }
                    .toSet()
            } else null
            val validation = SpecValidator.validate(specJson, assetNames, maxFramesHint)
            if (!validation.ok || validation.spec == null || validation.meta == null) return null

            val metaFile = File(dir, "meta.json")
            val metaObj = if (metaFile.exists()) JSONObject(metaFile.readText(Charsets.UTF_8)) else JSONObject()
            val overridesFile = File(dir, "overrides.json")
            val overrides = if (overridesFile.exists()) {
                ExpressionResolver.decodeOverrides(overridesFile.readText(Charsets.UTF_8))
            } else emptyMap()

            val now = System.currentTimeMillis()
            ImportedWidget(
                id = dir.name,
                displayName = metaObj.optString("displayName", validation.meta.name).ifBlank { validation.meta.name },
                specJson = specJson,
                overrides = overrides,
                meta = validation.meta,
                spec = validation.spec,
                createdAtMillis = metaObj.optLong("createdAtMillis", now),
                updatedAtMillis = metaObj.optLong("updatedAtMillis", now),
                isBuiltIn = metaObj.optBoolean("isBuiltIn", false),
            )
        } catch (e: Exception) {
            Log.e(LOG_TAG, "Failed to read widget dir ${dir.name}", e)
            null
        }
    }

    fun loadWidgetAssets(id: String): Map<String, ByteArray> {
        val assetsDir = File(File(widgetsDir, sanitizeId(id)), "assets")
        if (!assetsDir.isDirectory) return emptyMap()
        val out = LinkedHashMap<String, ByteArray>()
        assetsDir.walkTopDown().filter { it.isFile }.forEach { file ->
            val rel = "assets/" + file.relativeTo(assetsDir).path.replace('\\', '/')
            out[rel] = file.readBytes()
        }
        return out
    }

    fun importWidget(
        specJson: String,
        displayNameOverride: String? = null,
        assets: Map<String, ByteArray> = emptyMap(),
    ): ImportedWidget? {
        val settings = loadSettings()
        val assetNames = if (assets.isNotEmpty()) assets.keys else null
        val validation = SpecValidator.validate(specJson, assetNames, settings.maxFrames)
        if (!validation.ok || validation.meta == null) return null

        val id = "w_${UUID.randomUUID().toString().take(8)}"
        val name = displayNameOverride?.trim()?.takeIf { it.isNotEmpty() } ?: validation.meta.name
        saveWidgetFiles(id, name, specJson, emptyMap(), assets, isBuiltIn = false)
        appendLog("INFO", "تم استيراد ودجت: $name ($id)")
        return loadWidgetById(id)
    }

    fun updateWidgetOverrides(id: String, overrides: Map<String, Any>): ImportedWidget? {
        val existing = loadWidgetById(id) ?: return null
        val dir = File(widgetsDir, sanitizeId(id))
        File(dir, "overrides.json").writeText(ExpressionResolver.encodeOverrides(overrides), Charsets.UTF_8)
        updateMetaTimestamp(dir, existing.displayName, existing.createdAtMillis, existing.isBuiltIn)
        clearFramesFor(id)
        appendLog("INFO", "تم حفظ تعديلات الودجت: ${existing.displayName}")
        return loadWidgetById(id)
    }

    fun renameWidget(id: String, newName: String): ImportedWidget? {
        val clean = newName.trim().take(60)
        if (clean.isEmpty()) return null
        val existing = loadWidgetById(id) ?: return null
        val dir = File(widgetsDir, sanitizeId(id))
        updateMetaTimestamp(dir, clean, existing.createdAtMillis, existing.isBuiltIn)
        appendLog("INFO", "تمت إعادة تسمية ودجت إلى: $clean")
        return loadWidgetById(id)
    }

    fun duplicateWidget(id: String): ImportedWidget? {
        val existing = loadWidgetById(id) ?: return null
        val newId = "w_${UUID.randomUUID().toString().take(8)}"
        val copyName = "${existing.displayName} (نسخة)".take(60)
        val assets = loadWidgetAssets(id)
        saveWidgetFiles(newId, copyName, existing.specJson, existing.overrides, assets, isBuiltIn = false)
        appendLog("INFO", "تم تكرار ودجت: ${existing.displayName}")
        return loadWidgetById(newId)
    }

    fun deleteWidget(id: String) {
        val dir = File(widgetsDir, sanitizeId(id))
        if (dir.exists()) dir.deleteRecursively()
        clearFramesFor(id)
        // Clean up any appWidget mappings pointing to this deleted spec
        val editor = prefs.edit()
        for ((key, value) in prefs.all) {
            if (key.startsWith(KEY_WIDGET_MAP_PREFIX) && value == id) {
                editor.remove(key)
            }
        }
        editor.apply()
        appendLog("INFO", "تم حذف الودجت: $id")
    }

    private fun saveWidgetFiles(
        id: String,
        displayName: String,
        specJson: String,
        overrides: Map<String, Any>,
        assets: Map<String, ByteArray>,
        isBuiltIn: Boolean,
    ) {
        val dir = File(widgetsDir, sanitizeId(id)).apply { mkdirs() }
        File(dir, "spec.json").writeText(specJson, Charsets.UTF_8)
        File(dir, "overrides.json").writeText(ExpressionResolver.encodeOverrides(overrides), Charsets.UTF_8)
        val now = System.currentTimeMillis()
        updateMetaTimestamp(dir, displayName, now, isBuiltIn)
        if (assets.isNotEmpty()) {
            val assetsRoot = File(dir, "assets").apply { mkdirs() }
            val canonicalRoot = assetsRoot.canonicalPath + File.separator
            for ((rel, bytes) in assets) {
                val cleanRel = rel.removePrefix("assets/")
                val outFile = File(assetsRoot, cleanRel)
                if (!outFile.canonicalPath.startsWith(canonicalRoot)) continue
                outFile.parentFile?.mkdirs()
                outFile.writeBytes(bytes)
            }
        }
    }

    private fun updateMetaTimestamp(dir: File, displayName: String, createdAt: Long, isBuiltIn: Boolean) {
        val meta = JSONObject().apply {
            put("displayName", displayName)
            put("createdAtMillis", createdAt)
            put("updatedAtMillis", System.currentTimeMillis())
            put("isBuiltIn", isBuiltIn)
        }
        File(dir, "meta.json").writeText(meta.toString(2), Charsets.UTF_8)
    }

    fun loadSettings(): AppSettings = AppSettings(
        githubUser = prefs.getString(KEY_GITHUB_USER, "").orEmpty(),
        refreshIntervalMin = prefs.getInt(KEY_REFRESH_MIN, 30).coerceIn(15, 360),
        maxFrames = prefs.getInt(KEY_MAX_FRAMES, 16).coerceIn(4, 120),
        maxFps = prefs.getInt(KEY_MAX_FPS, 4).coerceIn(1, 60),
        resolutionScale = prefs.getFloat(KEY_RES_SCALE, 1.0f).coerceIn(0.5f, 2.0f),
        safetyFactor = prefs.getFloat(KEY_SAFETY, 0.55f).coerceIn(0.2f, 0.9f),
        themeMode = ThemeMode.DARK,
        useDynamicColor = false,
        language = prefs.getString(KEY_LANGUAGE, "ar") ?: "ar",
    )

    fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putString(KEY_GITHUB_USER, settings.githubUser.trim())
            .putInt(KEY_REFRESH_MIN, settings.refreshIntervalMin.coerceIn(15, 360))
            .putInt(KEY_MAX_FRAMES, settings.maxFrames.coerceIn(4, 120))
            .putInt(KEY_MAX_FPS, settings.maxFps.coerceIn(1, 60))
            .putFloat(KEY_RES_SCALE, settings.resolutionScale.coerceIn(0.5f, 2.0f))
            .putFloat(KEY_SAFETY, settings.safetyFactor.coerceIn(0.2f, 0.9f))
            .putString(KEY_THEME_MODE, ThemeMode.DARK.wire)
            .putBoolean(KEY_DYNAMIC_COLOR, false)
            .putString(KEY_LANGUAGE, if (settings.language == "en") "en" else "ar")
            .apply()
        appendLog("INFO", "تم تحديث الإعدادات (GitHub: ${settings.githubUser.ifBlank { "غير محدد" }}، إطارات: ${settings.maxFrames}, لغة: ${settings.language}).")
    }

    // GitHub cache persistence
    fun saveGithubCache(data: GithubData) {
        val file = File(dataDir, "github_${sanitizeId(data.user.lowercase(Locale.US))}.json")
        file.writeText(GithubContributionsParser.toJson(data), Charsets.UTF_8)
        prefs.edit()
            .putString(KEY_LAST_FETCH_STATUS, "نجح (@${data.user} · ${data.days.size} يوم · ستريك ${data.streak.current})")
            .putLong(KEY_LAST_FETCH_MS, System.currentTimeMillis())
            .apply()
    }

    fun recordFetchFailure(message: String) {
        prefs.edit()
            .putString(KEY_LAST_FETCH_STATUS, "فشل: $message")
            .putLong(KEY_LAST_FETCH_MS, System.currentTimeMillis())
            .apply()
        appendLog("WARN", "فشل جلب GitHub: $message")
    }

    fun loadGithubCache(user: String): GithubData? {
        if (user.isBlank()) return null
        val file = File(dataDir, "github_${sanitizeId(user.lowercase(Locale.US))}.json")
        if (!file.exists()) return null
        return GithubContributionsParser.fromJson(file.readText(Charsets.UTF_8))
    }

    fun getLastFetchSummary(): Pair<String, Long> =
        prefs.getString(KEY_LAST_FETCH_STATUS, "لم يتم الجلب بعد").orEmpty() to prefs.getLong(KEY_LAST_FETCH_MS, 0L)

    // appWidgetId -> widgetSpecId mapping (Section 7.3)
    fun bindAppWidget(appWidgetId: Int, widgetId: String) {
        prefs.edit().putString("$KEY_WIDGET_MAP_PREFIX$appWidgetId", widgetId).apply()
        appendLog("INFO", "تم ربط ودجت الشاشة #$appWidgetId بالملف $widgetId")
    }

    fun getBoundWidgetId(appWidgetId: Int): String? =
        prefs.getString("$KEY_WIDGET_MAP_PREFIX$appWidgetId", null)

    fun unbindAppWidget(appWidgetId: Int) {
        prefs.edit().remove("$KEY_WIDGET_MAP_PREFIX$appWidgetId").apply()
    }

    fun getAllBoundAppWidgetIds(): Map<Int, String> {
        val out = LinkedHashMap<Int, String>()
        for ((k, v) in prefs.all) {
            if (k.startsWith(KEY_WIDGET_MAP_PREFIX) && v is String) {
                val id = k.removePrefix(KEY_WIDGET_MAP_PREFIX).toIntOrNull()
                if (id != null) out[id] = v
            }
        }
        return out
    }

    // Frame cache management
    fun clearAllFrameCache(): Long {
        val size = dirSize(framesCacheDir)
        framesCacheDir.deleteRecursively()
        framesCacheDir.mkdirs()
        appendLog("INFO", "تم مسح كاش الإطارات (${size / 1024} KB).")
        return size
    }

    fun clearFramesFor(widgetId: String) {
        val dir = File(framesCacheDir, sanitizeId(widgetId))
        if (dir.exists()) dir.deleteRecursively()
    }

    fun getFrameCacheBytes(): Long = dirSize(framesCacheDir)

    private fun dirSize(dir: File): Long {
        if (!dir.exists()) return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    // Runtime data assembly (real battery + clock + cached GitHub)
    fun buildRuntimeData(widgetId: String? = null): WidgetRuntimeData {
        val settings = loadSettings()
        val cached = loadGithubCache(settings.githubUser)
        val (batteryPct, charging) = readBatteryState()
        val assets = if (widgetId != null) loadWidgetAssets(widgetId) else emptyMap()
        return WidgetRuntimeData(
            githubUser = settings.githubUser,
            github = cached,
            batteryLevel = batteryPct,
            batteryCharging = charging,
            timeEpochMillis = System.currentTimeMillis(),
            assets = assets,
        )
    }

    fun readBatteryState(): Pair<Int, Boolean> {
        return try {
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 100
            pct to charging
        } catch (_: Exception) {
            100 to false
        }
    }

    // Diagnostic ring-buffer log (always logged with tag WidgetLab per Section 10.3)
    fun appendLog(level: String, message: String) {
        when (level) {
            "ERROR" -> Log.e(LOG_TAG, message)
            "WARN" -> Log.w(LOG_TAG, message)
            else -> Log.i(LOG_TAG, message)
        }
        synchronized(logLock) {
            val current = loadLogsLocked().toMutableList()
            current.add(0, DiagnosticLogEntry(System.currentTimeMillis(), level, message))
            val trimmed = current.take(MAX_LOG_ENTRIES)
            val arr = JSONArray()
            for (entry in trimmed) {
                arr.put(JSONObject().apply {
                    put("t", entry.timestampMillis)
                    put("l", entry.level)
                    put("m", entry.message)
                })
            }
            prefs.edit().putString(KEY_LOGS, arr.toString()).apply()
        }
    }

    fun loadLogs(): List<DiagnosticLogEntry> = synchronized(logLock) { loadLogsLocked() }

    private fun loadLogsLocked(): List<DiagnosticLogEntry> {
        val raw = prefs.getString(KEY_LOGS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                DiagnosticLogEntry(
                    timestampMillis = obj.optLong("t", 0L),
                    level = obj.optString("l", "INFO"),
                    message = obj.optString("m", ""),
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun clearLogs() {
        synchronized(logLock) {
            prefs.edit().remove(KEY_LOGS).apply()
        }
    }

    fun collectDeviceMetrics(): DeviceMetrics {
        val dm = context.resources.displayMetrics
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolveInfo = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.resolveActivity(homeIntent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            }
        } catch (_: Exception) {
            null
        }
        val launcherPkg = resolveInfo?.activityInfo?.packageName ?: "غير معروف"
        val colorOs = readSystemPropHint()

        return DeviceMetrics(
            screenWidthPx = dm.widthPixels,
            screenHeightPx = dm.heightPixels,
            density = dm.density,
            densityDpi = dm.densityDpi,
            primaryAbi = Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown",
            supportedAbis = Build.SUPPORTED_ABIS.toList(),
            androidVersion = Build.VERSION.RELEASE ?: "unknown",
            sdkInt = Build.VERSION.SDK_INT,
            manufacturer = Build.MANUFACTURER ?: "unknown",
            model = Build.MODEL ?: "unknown",
            defaultLauncher = launcherPkg,
            colorOsHint = colorOs,
        )
    }

    private fun readSystemPropHint(): String {
        val isOppo = Build.MANUFACTURER.equals("OPPO", ignoreCase = true) ||
            Build.BRAND.equals("OPPO", ignoreCase = true) ||
            Build.BRAND.equals("OnePlus", ignoreCase = true) ||
            Build.BRAND.equals("realme", ignoreCase = true)
        return if (isOppo) "ColorOS/OxygenOS (${Build.DISPLAY})" else Build.DISPLAY
    }

    fun formatTimestamp(ms: Long): String {
        if (ms <= 0L) return "—"
        return SimpleDateFormat("HH:mm · yyyy-MM-dd", Locale.US).format(Date(ms))
    }

    private fun sanitizeId(raw: String): String = raw.replace(Regex("[^a-zA-Z0-9_-]"), "_")
}
