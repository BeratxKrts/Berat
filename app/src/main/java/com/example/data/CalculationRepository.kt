package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CalculationRepository(private val dao: CalculationDao) {

    val history: Flow<List<CalculationRecord>> = dao.getAllCalculations()
    val stats: Flow<AppStatsEntity?> = dao.getAppStats()

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun getCurrentDateString(): String = dateFormat.format(Date())

    suspend fun addCalculation(expression: String, result: String, currentStats: AppStatsEntity?) {
        // Record calculation
        dao.insertCalculation(CalculationRecord(expression = expression, result = result))

        // Update stats
        val today = getCurrentDateString()
        val isNewDay = currentStats?.lastDateString != today

        val newFantaToday = if (isNewDay) 1 else (currentStats?.fantaDrunkToday ?: 0) + 1
        val newTotalCalculations = (currentStats?.totalCalculations ?: 0) + 1

        dao.upsertAppStats(
            AppStatsEntity(
                id = 1,
                fantaDrunkToday = newFantaToday,
                totalCalculations = newTotalCalculations,
                lastDateString = today
            )
        )
    }

    suspend fun manualFantaOffer(currentStats: AppStatsEntity?) {
        val today = getCurrentDateString()
        val isNewDay = currentStats?.lastDateString != today

        val newFantaToday = if (isNewDay) 1 else (currentStats?.fantaDrunkToday ?: 0) + 1
        val totalCalcs = currentStats?.totalCalculations ?: 0

        dao.upsertAppStats(
            AppStatsEntity(
                id = 1,
                fantaDrunkToday = newFantaToday,
                totalCalculations = totalCalcs,
                lastDateString = today
            )
        )
    }

    suspend fun clearHistory() {
        dao.clearHistory()
    }
}
