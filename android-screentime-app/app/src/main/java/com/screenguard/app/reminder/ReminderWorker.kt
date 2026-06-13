package com.screenguard.app.reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.screenguard.app.data.UserPrefs
import kotlinx.coroutines.flow.first

/** Fires every 20 minutes; shows the 20-20-20 eye-break notification if enabled. */
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val enabled = UserPrefs(applicationContext).state.first().reminderEnabled
        if (enabled) {
            NotificationHelper.showReminder(applicationContext)
        }
        return Result.success()
    }
}
