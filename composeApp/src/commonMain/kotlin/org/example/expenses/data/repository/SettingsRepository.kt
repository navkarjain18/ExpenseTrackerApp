package org.example.expenses.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.example.expenses.data.local.dao.SettingsDao
import org.example.expenses.data.local.entity.SettingsEntity

interface SettingsRepository {
    fun getBudget(): Flow<Double>
    suspend fun setBudget(amount: Double)
    fun getCurrency(): Flow<String>
    suspend fun setCurrency(symbol: String)
}

class SettingsRepositoryImpl(
    private val dao: SettingsDao
) : SettingsRepository {

    override fun getBudget(): Flow<Double> {
        return dao.getSetting("budget").map { it?.value?.toDoubleOrNull() ?: 5000.0 }
    }

    override suspend fun setBudget(amount: Double) {
        dao.insert(SettingsEntity("budget", amount.toString()))
    }

    override fun getCurrency(): Flow<String> {
        return dao.getSetting("currency").map { it?.value ?: "$" }
    }

    override suspend fun setCurrency(symbol: String) {
        dao.insert(SettingsEntity("currency", symbol))
    }
}
