package org.example.expenses.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.example.expenses.domain.repository.SettingsRepository

/**
 * Use case to get and set the monthly budget.
 */
class ManageBudgetUseCase(private val repository: SettingsRepository) {
    fun getBudget(): Flow<Double> = repository.getBudget()
    
    suspend fun setBudget(amount: Double) = repository.setBudget(amount)
}

/**
 * Use case to get and set the preferred currency.
 */
class ManageCurrencyUseCase(private val repository: SettingsRepository) {
    fun getCurrency(): Flow<String> = repository.getCurrency()
    
    suspend fun setCurrency(symbol: String) = repository.setCurrency(symbol)
}
