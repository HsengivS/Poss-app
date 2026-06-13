package com.screenguard.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyUsageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: DailyUsageEntity)

    @Query("SELECT * FROM daily_usage ORDER BY date DESC LIMIT :limit")
    fun recent(limit: Int): Flow<List<DailyUsageEntity>>

    @Query("SELECT * FROM daily_usage WHERE date = :date LIMIT 1")
    suspend fun byDate(date: String): DailyUsageEntity?
}
