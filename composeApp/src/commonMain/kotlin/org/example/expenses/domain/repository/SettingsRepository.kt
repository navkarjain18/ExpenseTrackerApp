package org.example.expenses.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun getBudget(): Flow<Double>
    suspend fun setBudget(amount: Double)
    fun getCurrency(): Flow<String>
    suspend fun setCurrency(symbol: String)
}
