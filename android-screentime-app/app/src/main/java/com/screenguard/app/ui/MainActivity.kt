package com.screenguard.app.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.screenguard.app.reminder.ReminderScheduler
import com.screenguard.app.tracking.SyncScheduler
import com.screenguard.app.ui.theme.ScreenGuardTheme

class MainActivity : ComponentActivity() {

    private val viewModel: DashboardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val requestNotificationPermission =
                registerForActivityResult(ActivityResultContracts.RequestPermission()) {}
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        ReminderScheduler.schedule(this)
        SyncScheduler.schedule(this)

        setContent {
            ScreenGuardTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                DashboardScreen(
                    state = uiState,
                    onGrantAccess = {
                        startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                    },
                    onToggleReminder = { enabled -> viewModel.setReminderEnabled(enabled) }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshAccess()
    }
}
