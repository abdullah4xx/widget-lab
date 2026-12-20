package com.example

import android.app.Application
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.example.data.WidgetRepository
import com.example.engine.WidgetRenderer
import com.example.work.WidgetRefreshJobService

/**
 * Application entry point for Widget Lab.
 * Seeds built-in validated specs, loads bundled Arabic/Mono fonts, and schedules background refresh.
 */
class WidgetLabApp : Application() {
    lateinit var repository: WidgetRepository
        private set

    lateinit var arabicTypeface: Typeface
        private set

    lateinit var monoTypeface: Typeface
        private set

    override fun onCreate() {
        super.onCreate()
        repository = WidgetRepository(this)
        repository.ensureSeeded()

        arabicTypeface = try {
            ResourcesCompat.getFont(this, R.font.cairo) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
        monoTypeface = try {
            ResourcesCompat.getFont(this, R.font.jetbrains_mono) ?: Typeface.MONOSPACE
        } catch (_: Exception) {
            Typeface.MONOSPACE
        }

        val settings = repository.loadSettings()
        WidgetRefreshJobService.schedule(this, settings.refreshIntervalMin)
    }

    fun createRenderer(): WidgetRenderer = WidgetRenderer(
        defaultTypeface = arabicTypeface,
        monoTypeface = monoTypeface,
    )
}
