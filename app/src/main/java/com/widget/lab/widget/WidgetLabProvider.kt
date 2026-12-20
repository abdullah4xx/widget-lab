package com.widget.lab.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.widget.lab.WidgetLabApp
import com.widget.lab.net.GithubFetcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Resizable home screen AppWidgetProvider for Widget Lab (Section 7.2 & 7.3).
 */
class WidgetLabProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        val scope = (context.applicationContext as? WidgetLabApp)?.appScope ?: CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope.launch {
            try {
                for (id in appWidgetIds) {
                    WidgetFrameUpdater.updateWidget(context, appWidgetManager, id)
                }
            } finally {
                pending.finish()
            }
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        val pending = goAsync()
        val scope = (context.applicationContext as? WidgetLabApp)?.appScope ?: CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope.launch {
            try {
                WidgetFrameUpdater.updateWidget(context, appWidgetManager, appWidgetId)
            } finally {
                pending.finish()
            }
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val app = context.applicationContext as? WidgetLabApp ?: return
        for (id in appWidgetIds) {
            app.repository.unbindAppWidget(id)
        }
        app.repository.appendLog("INFO", "تم حذف ${appWidgetIds.size} ودجت من الشاشة الرئيسية.")
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == WidgetFrameUpdater.ACTION_REFRESH_WIDGET) {
            val app = context.applicationContext as? WidgetLabApp ?: return
            val pinnedSpecId = intent.getStringExtra("pinned_spec_id")
            val pinnedWidgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            if (pinnedSpecId != null && pinnedWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                app.repository.bindAppWidget(pinnedWidgetId, pinnedSpecId)
            }

            val targetId = intent.getIntExtra(WidgetFrameUpdater.EXTRA_WIDGET_ID, pinnedWidgetId)
            val pending = goAsync()
            app.appScope.launch {
                try {
                    val user = app.repository.loadSettings().githubUser
                    if (user.isNotBlank()) {
                        when (val res = GithubFetcher.fetchContributions(user)) {
                            is GithubFetcher.FetchResult.Success -> app.repository.saveGithubCache(res.data)
                            is GithubFetcher.FetchResult.Failure -> app.repository.recordFetchFailure(res.message)
                        }
                    }
                    val manager = AppWidgetManager.getInstance(context)
                    if (targetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                        WidgetFrameUpdater.updateWidget(context, manager, targetId)
                    } else {
                        WidgetFrameUpdater.updateAllActiveWidgets(context)
                    }
                } finally {
                    pending.finish()
                }
            }
        }
    }
}
