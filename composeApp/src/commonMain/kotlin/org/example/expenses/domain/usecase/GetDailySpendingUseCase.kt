package org.example.expenses.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.example.expenses.domain.model.DailySpending
import org.example.expenses.domain.repository.TransactionRepository

class GetDailySpendingUseCase(
    private val repository: TransactionRepository
) {
    operator fun invoke(startDate: Long, endDate: Long): Flow<List<DailySpending>> {
        return repository.getDailySpending(startDate, endDate)
    }
}
