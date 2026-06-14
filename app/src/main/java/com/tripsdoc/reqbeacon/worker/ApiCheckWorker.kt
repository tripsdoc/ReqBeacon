package com.tripsdoc.reqbeacon.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.tripsdoc.reqbeacon.data.db.AppDatabase
import com.tripsdoc.reqbeacon.repository.ApiRepository

class ApiCheckWorker(
    context: Context,
    params: WorkerParameters
): CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return try {
            val db = AppDatabase.getInstance(applicationContext)
            val repository = ApiRepository(db.apiDao())

            repository.checkAllApis(
                maxConcurrent = 5
            )

            Result.success()

        } catch (e: Exception) {
            Result.retry()
        }
    }

}