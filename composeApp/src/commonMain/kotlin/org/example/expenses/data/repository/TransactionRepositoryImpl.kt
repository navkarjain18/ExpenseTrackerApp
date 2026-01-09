package org.example.expenses.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Instant
import org.example.expenses.data.local.dao.TransactionDao
import org.example.expenses.data.local.entity.TransactionEntity
import org.example.expenses.domain.model.Transaction
import org.example.expenses.domain.model.TransactionType
import org.example.expenses.domain.repository.CategorySpending
import org.example.expenses.domain.repository.TransactionRepository
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.example.expenses.domain.model.DailySpending
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.days

class TransactionRepositoryImpl(
    private val dao: TransactionDao
) : TransactionRepository {

    override fun getAllTransactions(): Flow<List<Transaction>> {
        return dao.getAllTransactions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getRecentTransactions(limit: Int): Flow<List<Transaction>> {
        return dao.getAllTransactions().map { entities ->
            entities.take(limit).map { it.toDomain() }
        }
    }

    override suspend fun addTransaction(transaction: Transaction) {
        dao.insert(transaction.toEntity())
    }

    override suspend fun updateTransaction(transaction: Transaction) {
        dao.update(transaction.toEntity())
    }

    override suspend fun deleteTransaction(transaction: Transaction) {
        dao.delete(transaction.toEntity())
    }

    override suspend fun getTransactionById(id: Long): Transaction? {
        return dao.getTransactionById(id)?.toDomain()
    }

    override fun getTotalExpense(): Flow<Double> {
        return dao.getTotalExpense().map { it ?: 0.0 }
    }

    override fun getTotalIncome(): Flow<Double> {
        return dao.getTotalIncome().map { it ?: 0.0 }
    }

    override fun getSpendingByCategory(): Flow<List<CategorySpending>> {
        return dao.getSpendingByCategory().map { tuples ->
            tuples.map { tuple ->
                CategorySpending(
                    categoryName = tuple.categoryName,
                    total = tuple.total
                )
            }
        }
    }

    override fun getSpendingByCategory(startDate: Long, endDate: Long): Flow<List<CategorySpending>> {
        return dao.getSpendingByCategoryInDateRange(startDate, endDate).map { tuples ->
            tuples.map { tuple ->
                CategorySpending(
                    categoryName = tuple.categoryName,
                    total = tuple.total
                )
            }
        }
    }

    override fun getDailySpending(startDate: Long, endDate: Long): Flow<List<DailySpending>> {
        return dao.getTransactionsByDateRange(startDate, endDate).map { entities ->
            entities
                .filter { it.type == TransactionType.EXPENSE.name }
                .groupBy { 
                    Instant.fromEpochMilliseconds(it.date)
                        .toLocalDateTime(TimeZone.currentSystemDefault())
                        .date 
                }
                .map { (date, transactions) ->
                    DailySpending(
                        date = date,
                        amount = transactions.sumOf { it.amount }
                    )
                }
                .sortedBy { it.date }
        }
    }

    override suspend fun seedSampleData() {
        val categories = listOf("Food", "Transport", "Entertainment", "Shopping", "Bills", "Health")
        val random = kotlin.random.Random
        val now = kotlinx.datetime.Clock.System.now()
        
        repeat(30) {
            val daysAgo = random.nextInt(0, 14)
            val date = now.minus(daysAgo.days)
            
            val type = if (random.nextDouble() > 0.8) TransactionType.INCOME else TransactionType.EXPENSE
            val category = if (type == TransactionType.INCOME) "Salary" else categories.random()
            val amount = if (type == TransactionType.INCOME) random.nextDouble(1000.0, 5000.0) else random.nextDouble(10.0, 200.0)
            
            val transaction = Transaction(
                id = 0,
                amount = amount.roundToInt().toDouble(),
                categoryName = category,
                note = "Sample Data",
                date = date,
                type = type
            )
            addTransaction(transaction)
        }
    }

    override suspend fun deleteAllTransactions() {
        dao.deleteAll()
    }

    private fun TransactionEntity.toDomain(): Transaction {
        return Transaction(
            id = id,
            amount = amount,
            categoryName = categoryName,
            note = note,
            date = Instant.fromEpochMilliseconds(date),
            type = TransactionType.valueOf(type)
        )
    }

    private fun Transaction.toEntity(): TransactionEntity {
        return TransactionEntity(
            id = id,
            amount = amount,
            categoryName = categoryName,
            note = note,
            date = date.toEpochMilliseconds(),
            type = type.name
        )
    }
}
