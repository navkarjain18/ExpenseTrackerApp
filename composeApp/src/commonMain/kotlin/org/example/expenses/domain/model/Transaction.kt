package org.example.expenses.domain.model

import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class Transaction(
    val id: Long = 0,
    val amount: Double,
    val categoryName: String,
    val note: String?,
    val date: Instant,
    val type: TransactionType
)

@Serializable
enum class TransactionType {
    INCOME, EXPENSE
}
