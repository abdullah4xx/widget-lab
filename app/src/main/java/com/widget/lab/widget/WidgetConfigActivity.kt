package com.widget.lab.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.widget.lab.MainActivity
import com.widget.lab.WidgetLabApp
import com.widget.lab.ui.components.WidgetThumbnailPreview
import com.widget.lab.ui.design.colors.ObsidianColors
import com.widget.lab.ui.design.components.BadgeTone
import com.widget.lab.ui.design.components.ObsidianEmptyState
import com.widget.lab.ui.design.components.ObsidianSectionHeader
import com.widget.lab.ui.design.components.ObsidianStatusBadge
import com.widget.lab.ui.design.shapes.ObsidianShapes
import com.widget.lab.ui.design.spacing.ObsidianSpacing
import com.widget.lab.ui.design.typography.ObsidianTypography
import com.widget.lab.ui.theme.WidgetLabTheme
import kotlinx.coroutines.launch

/**
 * Widget configuration & reconfiguration activity styled with Obsidian Creative Studio.
 */
class WidgetConfigActivity : ComponentActivity() {
    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setResult(RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val app = application as WidgetLabApp
        val widgets = app.repository.loadAllWidgets()
        val runtimeData = app.repository.buildRuntimeData()
        val currentBound = app.repository.getBoundWidgetId(appWidgetId)

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WidgetLabTheme {
                    Scaffold(
                        containerColor = ObsidianColors.MainBackground,
                        contentWindowInsets = WindowInsets.safeDrawing,
                    ) { innerPadding ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(ObsidianColors.MainBackground)
                                .padding(innerPadding)
                                .padding(horizontal = ObsidianSpacing.md, vertical = ObsidianSpacing.md),
                        ) {
                            ObsidianSectionHeader(
                                title = "اختر الودجت المعروض",
                                subtitle = "ربط التصميم بوحدة الشاشة الرئيسية #$appWidgetId",
                                badge = "#$appWidgetId",
                            )
                            Spacer(Modifier.height(ObsidianSpacing.md))

                            if (widgets.isEmpty()) {
                                ObsidianEmptyState(
                                    icon = Icons.Outlined.Widgets,
                                    title = "لا توجد ودجات محفوظة حالياً",
                                    description = "افتح استوديو الودجات لاستيراد أو تجهيز أحد القوالب أولاً.",
                                    actionLabel = "فتح الاستوديو",
                                    onAction = {
                                        startActivity(Intent(this@WidgetConfigActivity, MainActivity::class.java))
                                        finish()
                                    },
                                )
                            } else {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                                    contentPadding = PaddingValues(bottom = ObsidianSpacing.xl),
                                ) {
                                    items(widgets, key = { it.id }) { item ->
                                        val isSelected = item.id == currentBound
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(ObsidianShapes.card)
                                                .clickable { selectWidgetAndFinish(app, item.id) },
                                            shape = ObsidianShapes.card,
                                            color = if (isSelected) ObsidianColors.SecondarySurface else ObsidianColors.PrimarySurface,
                                            border = BorderStroke(
                                                width = if (isSelected) 1.5.dp else 1.dp,
                                                color = if (isSelected) ObsidianColors.AccentBorder else ObsidianColors.Divider,
                                            ),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(ObsidianSpacing.sm),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                                            ) {
                                                WidgetThumbnailPreview(
                                                    spec = item.spec,
                                                    overrides = item.overrides,
                                                    runtimeData = runtimeData,
                                                    modifier = Modifier.width(104.dp),
                                                )
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.xxs),
                                                ) {
                                                    Text(
                                                        text = item.displayName,
                                                        style = ObsidianTypography.titleCompact,
                                                        color = ObsidianColors.PrimaryText,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                    Row(horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xxs)) {
                                                        ObsidianStatusBadge(
                                                            text = "${item.meta.cols}×${item.meta.rows}",
                                                            monospace = true,
                                                        )
                                                        if (isSelected) {
                                                            ObsidianStatusBadge(
                                                                text = "مرتبط حالياً",
                                                                tone = BadgeTone.ACCENT,
                                                            )
                                                        }
                                                    }
                                                }
                                                Icon(
                                                    imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.Widgets,
                                                    contentDescription = null,
                                                    tint = if (isSelected) ObsidianColors.Accent else ObsidianColors.MutedText,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun selectWidgetAndFinish(app: WidgetLabApp, widgetId: String) {
        app.repository.bindAppWidget(appWidgetId, widgetId)
        val resultValue = Intent().apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
        setResult(RESULT_OK, resultValue)
        app.appScope.launch {
            WidgetFrameUpdater.updateWidget(
                context = applicationContext,
                manager = AppWidgetManager.getInstance(applicationContext),
                appWidgetId = appWidgetId,
            )
        }
        finish()
    }
}
