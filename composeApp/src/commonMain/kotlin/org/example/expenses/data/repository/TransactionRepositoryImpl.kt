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
