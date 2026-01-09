package org.example.expenses.domain.model

import kotlinx.datetime.LocalDate

data class DailySpending(
    val date: LocalDate,
    val amount: Double
)
