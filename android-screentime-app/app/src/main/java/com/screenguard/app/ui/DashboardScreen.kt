package com.screenguard.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.screenguard.app.data.DailyUsageEntity
import com.screenguard.app.util.formatDuration

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onGrantAccess: () -> Unit,
    onToggleReminder: (Boolean) -> Unit
) {
    Scaffold(topBar = {
        TopAppBar(title = { Text("ScreenGuard") })
    }) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!state.hasUsageAccess) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Permission needed", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            Text("ScreenGuard needs Usage Access to measure your screen time.")
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = onGrantAccess) { Text("Grant access") }
                        }
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Today", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Text(formatDuration(state.todayUsageMillis), style = MaterialTheme.typography.headlineMedium)
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        val streak = state.streakState
                        if (!streak.baselineComplete) {
                            Text("Building your baseline", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            Text("Day ${streak.baselineDayCount} of 7")
                            Spacer(Modifier.height(4.dp))
                            Text("We're learning your normal screen time. Streaks unlock after day 7.")
                        } else {
                            Text("Streak", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🔥", style = MaterialTheme.typography.headlineMedium)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "${streak.streakCount} day(s)",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (streak.streakTargetMillis >= 0) {
                                Spacer(Modifier.height(4.dp))
                                Text("Target: stay under ${formatDuration(streak.streakTargetMillis)} per day")
                            }
                        }
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("20-20-20 reminders", style = MaterialTheme.typography.titleMedium)
                            Switch(checked = state.streakState.reminderEnabled, onCheckedChange = onToggleReminder)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Every 20 minutes, look at something 20 feet away for 20 seconds.")
                    }
                }
            }

            if (state.history.isNotEmpty()) {
                item {
                    Text("History", style = MaterialTheme.typography.titleMedium)
                }
                items(state.history) { entry ->
                    HistoryRow(entry)
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(entry: DailyUsageEntity) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(entry.date)
        Text(formatDuration(entry.usageMillis))
    }
}
