package com.tripsdoc.reqbeacon

import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.tripsdoc.reqbeacon.worker.ApiCheckWorker
import java.util.concurrent.TimeUnit

class ApiStatusChecker: Application() {

    override fun onCreate() {
        super.onCreate()
        scheduleBackgroundChecker()
    }

    private fun scheduleBackgroundChecker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<ApiCheckWorker>(
            15,
            TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "api_status_checker_work",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
