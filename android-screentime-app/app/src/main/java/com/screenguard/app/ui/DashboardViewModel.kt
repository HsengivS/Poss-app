package com.screenguard.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.screenguard.app.data.DailyUsageEntity
import com.screenguard.app.data.ScreenTimeRepository
import com.screenguard.app.data.StreakState
import com.screenguard.app.data.UserPrefs
import com.screenguard.app.reminder.ReminderScheduler
import com.screenguard.app.tracking.UsageStatsHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val hasUsageAccess: Boolean = false,
    val todayUsageMillis: Long = 0L,
    val streakState: StreakState = StreakState(),
    val history: List<DailyUsageEntity> = emptyList()
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ScreenTimeRepository(application)
    private val userPrefs = UserPrefs(application)

    private val hasAccess = MutableStateFlow(UsageStatsHelper.hasUsageAccess(application))
    private val todayUsage = MutableStateFlow(0L)

    val uiState: StateFlow<DashboardUiState> = combine(
        hasAccess, todayUsage, repository.streakState, repository.recentHistory
    ) { access, today, streak, history ->
        DashboardUiState(access, today, streak, history)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, DashboardUiState())

    init {
        viewModelScope.launch {
            repository.syncCompletedDays()
        }
        viewModelScope.launch {
            while (true) {
                if (hasAccess.value) {
                    todayUsage.value = repository.todayUsageMillis()
                }
                delay(60_000)
            }
        }
    }

    fun refreshAccess() {
        hasAccess.value = UsageStatsHelper.hasUsageAccess(getApplication())
        if (hasAccess.value) {
            todayUsage.value = repository.todayUsageMillis()
        }
    }

    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPrefs.update { it.copy(reminderEnabled = enabled) }
            val app = getApplication<Application>()
            if (enabled) ReminderScheduler.schedule(app) else ReminderScheduler.cancel(app)
        }
    }
}
