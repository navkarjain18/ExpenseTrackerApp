package org.example.expenses.domain.repository

import kotlinx.coroutines.flow.Flow
import org.example.expenses.domain.model.Transaction
import org.example.expenses.domain.model.TransactionType

interface TransactionRepository {
    fun getAllTransactions(): Flow<List<Transaction>>
    fun getRecentTransactions(limit: Int): Flow<List<Transaction>> // Usually implemented via getAll and take, or specific query
    suspend fun addTransaction(transaction: Transaction)
    suspend fun updateTransaction(transaction: Transaction)
    suspend fun deleteTransaction(transaction: Transaction)
    suspend fun getTransactionById(id: Long): Transaction?
    fun getTotalExpense(): Flow<Double>
    fun getTotalIncome(): Flow<Double>
    fun getSpendingByCategory(): Flow<List<CategorySpending>>
    fun getSpendingByCategory(startDate: Long, endDate: Long): Flow<List<CategorySpending>>
    fun getDailySpending(startDate: Long, endDate: Long): Flow<List<org.example.expenses.domain.model.DailySpending>>
    suspend fun seedSampleData()
    suspend fun deleteAllTransactions()
}

data class CategorySpending(
    val categoryName: String,
    val total: Double
)
