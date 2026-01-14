package org.example.expenses.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class DailySpending(
    val date: LocalDate,
    val amount: Double
)
