package org.example.expenses.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.example.expenses.domain.model.Transaction
import org.example.expenses.domain.repository.TransactionRepository

import org.example.expenses.data.repository.SettingsRepository

class TransactionListViewModel(
    private val repository: TransactionRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {
    val currency: StateFlow<String> = settingsRepository.getCurrency()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "$")

    val transactions: StateFlow<List<Transaction>> = repository.getAllTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }
}
