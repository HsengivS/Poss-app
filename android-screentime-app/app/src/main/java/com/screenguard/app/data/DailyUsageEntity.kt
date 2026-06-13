package com.screenguard.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_usage")
data class DailyUsageEntity(
    @PrimaryKey val date: String,
    val usageMillis: Long,
    val streakAfterDay: Int
)
