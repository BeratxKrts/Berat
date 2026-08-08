package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CalculationDao {

    @Query("SELECT * FROM calculations ORDER BY timestamp DESC LIMIT 50")
    fun getAllCalculations(): Flow<List<CalculationRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalculation(record: CalculationRecord)

    @Query("DELETE FROM calculations")
    suspend fun clearHistory()

    @Query("SELECT * FROM app_stats WHERE id = 1")
    fun getAppStats(): Flow<AppStatsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppStats(stats: AppStatsEntity)
}
