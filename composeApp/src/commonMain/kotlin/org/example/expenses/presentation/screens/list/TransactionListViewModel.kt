package org.example.expenses.presentation.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.example.expenses.domain.model.Transaction
import org.example.expenses.domain.usecase.DeleteTransactionUseCase
import org.example.expenses.domain.usecase.GetAllTransactionsUseCase
import org.example.expenses.domain.usecase.ManageCurrencyUseCase

/**
 * ViewModel for the All Transactions list screen.
 * Handles deleting transactions and observing legal list.
 */
class TransactionListViewModel(
    private val getAllTransactionsUseCase: GetAllTransactionsUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val manageCurrencyUseCase: ManageCurrencyUseCase
) : ViewModel() {

    /**
     * User's selected currency.
     */
    val currency: StateFlow<String> = manageCurrencyUseCase.getCurrency()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "$")

    /**
     * Full list of transactions.
     */
    val transactions: StateFlow<List<Transaction>> = getAllTransactionsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Delete a transaction.
     */
    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            deleteTransactionUseCase(transaction)
        }
    }
}
