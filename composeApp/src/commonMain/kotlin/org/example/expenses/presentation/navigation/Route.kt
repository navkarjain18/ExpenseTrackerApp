package org.example.expenses.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class Route {
    @Serializable
    data object Home : Route()

    @Serializable
    data class AddTransaction(val transactionId: Long? = null) : Route()

    @Serializable
    data object Analytics : Route()

    @Serializable
    data object TransactionList : Route()

    @Serializable
    data object Settings : Route()

    @Serializable
    data object MainGraph : Route()
}
