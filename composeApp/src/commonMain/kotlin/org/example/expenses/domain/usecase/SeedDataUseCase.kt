package org.example.expenses.domain.usecase

import org.example.expenses.domain.repository.TransactionRepository

class SeedDataUseCase(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke() {
        repository.seedSampleData()
    }
}
