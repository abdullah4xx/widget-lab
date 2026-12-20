package com.widget.lab.work

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import com.widget.lab.WidgetLabApp
import com.widget.lab.net.GithubFetcher
import com.widget.lab.widget.WidgetFrameUpdater
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Periodic background data refresher using built-in Android JobScheduler (zero extra deps).
 * Enforces network constraint and updates home screen widgets only when data changes (Section 7.3).
 */
class WidgetRefreshJobService : JobService() {
    private var activeJob: Job? = null

    override fun onStartJob(params: JobParameters?): Boolean {
        val app = applicationContext as? WidgetLabApp ?: return false
        val repo = app.repository
        val settings = repo.loadSettings()

        activeJob?.cancel()
        activeJob = app.appScope.launch {
            var wasCancelled = false
            try {
                if (settings.githubUser.isNotBlank()) {
                    when (val result = GithubFetcher.fetchContributions(settings.githubUser)) {
                        is GithubFetcher.FetchResult.Success -> {
                            repo.saveGithubCache(result.data)
                            repo.appendLog("INFO", "تحديث تلقائي لـ GitHub (@${result.data.user}) اكتمل في ${result.elapsedMs}ms")
                        }
                        is GithubFetcher.FetchResult.Failure -> {
                            repo.recordFetchFailure(result.message)
                        }
                    }
                }
                WidgetFrameUpdater.updateAllActiveWidgets(app)
            } catch (ce: CancellationException) {
                wasCancelled = true
                throw ce
            } finally {
                if (!wasCancelled) {
                    jobFinished(params, false)
                }
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean {
        activeJob?.cancel()
        activeJob = null
        return true
    }

    override fun onDestroy() {
        activeJob?.cancel()
        activeJob = null
        super.onDestroy()
    }

    companion object {
        private const val JOB_ID = 7041

        fun schedule(context: Context, intervalMinutes: Int) {
            val scheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
            val clampedMin = intervalMinutes.coerceIn(15, 360)
            val component = ComponentName(context, WidgetRefreshJobService::class.java)
            val info = JobInfo.Builder(JOB_ID, component)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPeriodic(clampedMin * 60_000L)
                .setPersisted(false)
                .build()
            scheduler.schedule(info)
        }
    }
}
