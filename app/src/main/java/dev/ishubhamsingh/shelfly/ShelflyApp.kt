package dev.ishubhamsingh.shelfly

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.HiltAndroidApp
import dev.ishubhamsingh.shelfly.notifications.ExpiryWorker
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class ShelflyApp : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        scheduleExpiryWorker()
        clearStaleScanPhotos()
    }

    /**
     * Label photos are deleted after each scan, but a photo attached and never sent
     * (sheet dismissed, app killed) would otherwise sit in the cache. Anything older
     * than a day can't belong to a scan in progress.
     */
    private fun clearStaleScanPhotos() {
        Thread {
            val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1)
            File(cacheDir, "camera").listFiles()
                ?.filter { it.isFile && it.lastModified() < cutoff }
                ?.forEach { runCatching { it.delete() } }
        }.start()
    }

    private fun scheduleExpiryWorker() {
        val request = PeriodicWorkRequestBuilder<ExpiryWorker>(1, TimeUnit.DAYS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            ExpiryWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }
}
