package com.screenguard.app.tracking

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.screenguard.app.data.ScreenTimeRepository

/** Daily backup sync, in case the app isn't opened for a while. */
class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        ScreenTimeRepository(applicationContext).syncCompletedDays()
        return Result.success()
    }
}
