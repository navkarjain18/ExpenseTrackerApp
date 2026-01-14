package org.example.expenses.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class CategorySpending(
    val categoryName: String,
    val total: Double
)
