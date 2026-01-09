package org.example.expenses.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.example.expenses.domain.model.Transaction
import org.example.expenses.domain.repository.CategorySpending
import org.example.expenses.domain.repository.TransactionRepository

/**
 * Use case to retrieve all transactions.
 */
class GetAllTransactionsUseCase(private val repository: TransactionRepository) {
    operator fun invoke(): Flow<List<Transaction>> = repository.getAllTransactions()
}

/**
 * Use case to retrieve recent transactions with a limit.
 */
class GetRecentTransactionsUseCase(private val repository: TransactionRepository) {
    operator fun invoke(limit: Int): Flow<List<Transaction>> = repository.getRecentTransactions(limit)
}

/**
 * Use case to add a new transaction.
 */
class AddTransactionUseCase(private val repository: TransactionRepository) {
    suspend operator fun invoke(transaction: Transaction) = repository.addTransaction(transaction)
}

/**
 * Use case to update an existing transaction.
 */
class UpdateTransactionUseCase(private val repository: TransactionRepository) {
    suspend operator fun invoke(transaction: Transaction) = repository.updateTransaction(transaction)
}

/**
 * Use case to delete a transaction.
 */
class DeleteTransactionUseCase(private val repository: TransactionRepository) {
    suspend operator fun invoke(transaction: Transaction) = repository.deleteTransaction(transaction)
}

/**
 * Use case to get a transaction by ID.
 */
class GetTransactionByIdUseCase(private val repository: TransactionRepository) {
    suspend operator fun invoke(id: Long): Transaction? = repository.getTransactionById(id)
}

/**
 * Use case to get total expense.
 */
class GetTotalExpenseUseCase(private val repository: TransactionRepository) {
    operator fun invoke(): Flow<Double> = repository.getTotalExpense()
}

/**
 * Use case to get total income.
 */
class GetTotalIncomeUseCase(private val repository: TransactionRepository) {
    operator fun invoke(): Flow<Double> = repository.getTotalIncome()
}

/**
 * Use case to get spending categorized.
 * Supports optional date range filtering.
 */
class GetSpendingByCategoryUseCase(private val repository: TransactionRepository) {
    operator fun invoke(startDate: Long? = null, endDate: Long? = null): Flow<List<CategorySpending>> {
        return if (startDate != null && endDate != null) {
            repository.getSpendingByCategory(startDate, endDate)
        } else {
            repository.getSpendingByCategory()
        }
    }
}

/**
 * Use case to delete all transactions.
 */
class DeleteAllTransactionsUseCase(private val repository: TransactionRepository) {
    suspend operator fun invoke() = repository.deleteAllTransactions()
}
