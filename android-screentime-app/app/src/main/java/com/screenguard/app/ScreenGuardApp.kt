package com.screenguard.app

import android.app.Application
import com.screenguard.app.reminder.NotificationHelper

class ScreenGuardApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannel(this)
    }
}
