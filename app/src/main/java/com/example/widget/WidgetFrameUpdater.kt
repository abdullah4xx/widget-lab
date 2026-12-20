package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.WidgetLabApp
import com.example.data.ImportedWidget
import com.example.engine.ExpressionResolver
import com.example.engine.FrameBudget
import com.example.engine.OnTapAction
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

/**
 * Builds RemoteViews using Strategy A (`ViewFlipper` + `autoAdvanceViewId`) bounded by
 * the Section 6.3 memory budget formula: `budget = 6 * Sw * Sh * safety`.
 */
object WidgetFrameUpdater {
    const val ACTION_REFRESH_WIDGET = "com.aistudio.widgetlab.krtmpx.ACTION_REFRESH_WIDGET"
    const val EXTRA_WIDGET_ID = "extra_app_widget_id"

    fun updateAllActiveWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val component = ComponentName(context, WidgetLabProvider::class.java)
        val ids = manager.getAppWidgetIds(component)
        for (id in ids) {
            updateWidget(context, manager, id)
        }
    }

    fun updateWidgetsBoundToSpec(context: Context, specWidgetId: String) {
        val app = context.applicationContext as? WidgetLabApp ?: return
        val manager = AppWidgetManager.getInstance(context)
        val component = ComponentName(context, WidgetLabProvider::class.java)
        val ids = manager.getAppWidgetIds(component)
        for (id in ids) {
            if (app.repository.getBoundWidgetId(id) == specWidgetId) {
                updateWidget(context, manager, id)
            }
        }
    }

    fun updateWidget(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
        val app = context.applicationContext as? WidgetLabApp ?: return
        val repo = app.repository
        val settings = repo.loadSettings()

        val boundId = repo.getBoundWidgetId(appWidgetId)
        val widget = (boundId?.let { repo.loadWidgetById(it) })
            ?: repo.loadAllWidgets().firstOrNull()

        if (widget == null) {
            val emptyRv = RemoteViews(context.packageName, R.layout.widget_lab_static).apply {
                setViewVisibility(R.id.widget_placeholder_label, View.VISIBLE)
                setOnClickPendingIntent(R.id.widget_root, createOpenAppIntent(context, appWidgetId))
            }
            manager.updateAppWidget(appWidgetId, emptyRv)
            return
        }

        // Read actual orientation-aware launcher bounds (supporting Android 12+ OPTION_APPWIDGET_SIZES)
        val options: Bundle = manager.getAppWidgetOptions(appWidgetId)
        val dm = context.resources.displayMetrics
        val isLandscape = context.resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
        val reportedSizes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            @Suppress("DEPRECATION")
            options.getParcelableArrayList<android.util.SizeF>(AppWidgetManager.OPTION_APPWIDGET_SIZES)
        } else null
        val pickedSize = reportedSizes?.takeIf { it.isNotEmpty() }?.let { sizes ->
            if (isLandscape) sizes.maxByOrNull { it.width / it.height.coerceAtLeast(1f) }
            else sizes.minByOrNull { it.width / it.height.coerceAtLeast(1f) }
        }
        val wDp = (pickedSize?.width?.roundToInt() ?: if (isLandscape) {
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, widget.spec.size.cols * 80)
        } else {
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, widget.spec.size.cols * 80)
        }).coerceAtLeast(100)
        val hDp = (pickedSize?.height?.roundToInt() ?: if (isLandscape) {
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, widget.spec.size.rows * 68)
        } else {
            options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, widget.spec.size.rows * 68)
        }).coerceAtLeast(56)

        var targetWPx = (wDp * dm.density * settings.resolutionScale).roundToInt().coerceIn(220, 960)
        var targetHPx = (hDp * dm.density * settings.resolutionScale).roundToInt().coerceIn(96, 720)

        // Automatically step down resolution only if single frame exceeds reasonable Binder budget
        var budget = FrameBudget.calculate(
            screenW = dm.widthPixels,
            screenH = dm.heightPixels,
            widgetW = targetWPx,
            widgetH = targetHPx,
            safety = settings.safetyFactor.toDouble(),
            opaque = widget.spec.opaque,
        )
        if (budget.maxFrames < 4 && widget.spec.animation.fps > 1) {
            targetWPx = (targetWPx * 0.72f).roundToInt().coerceAtLeast(180)
            targetHPx = (targetHPx * 0.72f).roundToInt().coerceAtLeast(110)
            budget = FrameBudget.calculate(
                screenW = dm.widthPixels,
                screenH = dm.heightPixels,
                widgetW = targetWPx,
                widgetH = targetHPx,
                safety = settings.safetyFactor.toDouble(),
                opaque = widget.spec.opaque,
            )
        }

        val effectiveMaxFrames = minOf(settings.maxFrames, budget.maxFrames).coerceAtLeast(1)
        val effectiveFps = minOf(widget.spec.animation.fps, settings.maxFps).coerceAtLeast(1)
        val frameCount = ExpressionResolver.computeFrameCount(widget.spec, effectiveMaxFrames, effectiveFps)

        val renderer = app.createRenderer()
        val runtimeData = repo.buildRuntimeData(widget.id)
        val startMs = System.currentTimeMillis()

        val tapIntent = when (widget.spec.onTap) {
            OnTapAction.OPEN_APP -> createOpenAppIntent(context, appWidgetId)
            OnTapAction.REFRESH -> createRefreshIntent(context, appWidgetId)
            OnTapAction.NONE -> null
        }

        try {
            if (frameCount <= 1) {
                val bmp = renderer.renderFrame(widget.spec, widget.overrides, runtimeData, targetWPx, targetHPx, 0, 1)
                saveFramePreview(repo.framesCacheDir, widget.id, 0, bmp)
                val rv = RemoteViews(context.packageName, R.layout.widget_lab_static).apply {
                    setViewVisibility(R.id.widget_placeholder_label, View.GONE)
                    setImageViewBitmap(R.id.widget_static_image, bmp)
                    if (tapIntent != null) setOnClickPendingIntent(R.id.widget_root, tapIntent)
                }
                manager.updateAppWidget(appWidgetId, rv)
            } else {
                // Pick safe XML-defined ViewFlipper interval layout based on FPS
                val flipperLayout = when {
                    effectiveFps >= 4 -> R.layout.widget_lab_flipper_fast
                    effectiveFps >= 2 -> R.layout.widget_lab_flipper
                    else -> R.layout.widget_lab_flipper_slow
                }
                val rv = RemoteViews(context.packageName, flipperLayout)
                rv.removeAllViews(R.id.widget_flipper)
                if (tapIntent != null) {
                    rv.setOnClickPendingIntent(R.id.widget_root, tapIntent)
                }

                // Enforce hard cap to avoid Binder TransactionTooLargeException on OEM launchers
                val safeFrames = minOf(frameCount, 12)
                for (i in 0 until safeFrames) {
                    val bmp = renderer.renderFrame(widget.spec, widget.overrides, runtimeData, targetWPx, targetHPx, i, safeFrames)
                    saveFramePreview(repo.framesCacheDir, widget.id, i, bmp)
                    val frameRv = RemoteViews(context.packageName, R.layout.widget_lab_frame)
                    frameRv.setImageViewBitmap(R.id.widget_frame_image, bmp)
                    rv.addView(R.id.widget_flipper, frameRv)
                }
                manager.updateAppWidget(appWidgetId, rv)
                val elapsed = System.currentTimeMillis() - startMs
                repo.appendLog("INFO", "تم تحديث ودجت #${appWidgetId} (${widget.displayName}): ${safeFrames} إطار × ${targetWPx}x${targetHPx} في ${elapsed}ms")
            }
        } catch (e: Exception) {
            repo.appendLog("ERROR", "فشل رسم ودجت #$appWidgetId: ${e.message}")
            val fallback = RemoteViews(context.packageName, R.layout.widget_lab_static).apply {
                setViewVisibility(R.id.widget_placeholder_label, View.VISIBLE)
                setTextViewText(R.id.widget_placeholder_label, "تعذر رسم الودجت — افتح التطبيق للتشخيص")
                setOnClickPendingIntent(R.id.widget_root, createOpenAppIntent(context, appWidgetId))
            }
            manager.updateAppWidget(appWidgetId, fallback)
        }
    }

    private fun saveFramePreview(cacheRoot: File, widgetId: String, index: Int, bmp: Bitmap) {
        if (index != 0) return // Keep disk cache minimal for previews
        try {
            val dir = File(cacheRoot, widgetId).apply { mkdirs() }
            val outFile = File(dir, "frame_0.png")
            FileOutputStream(outFile).use { stream ->
                bmp.compress(Bitmap.CompressFormat.PNG, 90, stream)
            }
        } catch (_: Exception) {
            // Non-fatal cache write
        }
    }

    fun requestPinWidget(context: Context, widget: ImportedWidget): Boolean {
        val manager = AppWidgetManager.getInstance(context)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || !manager.isRequestPinAppWidgetSupported) {
            return false
        }
        val provider = ComponentName(context, WidgetLabProvider::class.java)
        val callbackIntent = Intent(context, WidgetLabProvider::class.java).apply {
            action = ACTION_REFRESH_WIDGET
            putExtra("pinned_spec_id", widget.id)
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        val successCallback = PendingIntent.getBroadcast(context, widget.id.hashCode(), callbackIntent, flags)
        return manager.requestPinAppWidget(provider, null, successCallback)
    }

    private fun createOpenAppIntent(context: Context, appWidgetId: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_WIDGET_ID, appWidgetId)
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getActivity(context, appWidgetId, intent, flags)
    }

    private fun createRefreshIntent(context: Context, appWidgetId: Int): PendingIntent {
        val intent = Intent(context, WidgetLabProvider::class.java).apply {
            action = ACTION_REFRESH_WIDGET
            putExtra(EXTRA_WIDGET_ID, appWidgetId)
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getBroadcast(context, appWidgetId + 10_000, intent, flags)
    }
}
