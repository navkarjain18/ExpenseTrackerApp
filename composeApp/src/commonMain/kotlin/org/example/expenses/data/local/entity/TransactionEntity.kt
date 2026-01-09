package org.example.expenses.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val categoryName: String, // Simplified for MVP (storing name directly or we can use ID later)
    val note: String?,
    val date: Long, // Epoch Milliseconds
    val type: String // "EXPENSE" or "INCOME"
)
