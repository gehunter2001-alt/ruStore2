package com.rustore.spokoynyvyhod.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.rustore.spokoynyvyhod.di.ServiceLocator

class DailyResetWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        ServiceLocator.repository(applicationContext).checkAndResetIfNeeded()
        return Result.success()
    }
}
