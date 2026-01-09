package org.example.expenses.presentation.add_transaction


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import org.example.expenses.domain.model.Transaction
import org.example.expenses.domain.model.TransactionType
import org.example.expenses.domain.repository.TransactionRepository

data class AddTransactionState(
    val id: Long? = null,
    val amount: String = "",
    val note: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val category: String = ""
)

class AddTransactionViewModel(
    private val repository: TransactionRepository,
    private val settingsRepository: org.example.expenses.data.repository.SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AddTransactionState())
    val state: StateFlow<AddTransactionState> = _state.asStateFlow()

    val currency = settingsRepository.getCurrency()

    fun loadTransaction(id: Long) {
        viewModelScope.launch {
            repository.getTransactionById(id)?.let { txn ->
                _state.update {
                    it.copy(
                        id = txn.id,
                        amount = txn.amount.toString(),
                        category = txn.categoryName,
                        note = txn.note ?: "",
                        type = txn.type
                    )
                }
            }
        }
    }

    fun onAmountChange(value: String) {
        _state.update { it.copy(amount = value) }
    }

    fun onNoteChange(value: String) {
        _state.update { it.copy(note = value) }
    }

    fun onTypeChange(value: TransactionType) {
        _state.update { it.copy(type = value) }
    }

    fun onCategoryChange(value: String) {
        _state.update { it.copy(category = value) }
    }

    fun deleteTransaction(onSuccess: () -> Unit) {
        val id = state.value.id ?: return
        viewModelScope.launch {
            repository.getTransactionById(id)?.let { transaction ->
                repository.deleteTransaction(transaction)
                onSuccess()
            }
        }
    }

    fun saveTransaction() {
        val currentState = _state.value
        val amountDouble = currentState.amount.toDoubleOrNull()
        if (amountDouble != null && amountDouble > 0) {
            viewModelScope.launch {
                val transaction = Transaction(
                    id = currentState.id ?: 0, // 0 for new (auto-generate in Room if 0) but Room usually ignores if 0? No, Room needs 0 for auto-inc usually, or nullable.
                    // Domain model ID is Long (not nullable usually).
                    // If ID is 0, Room treats as new if PrimaryKey(autoGenerate = true).
                    amount = amountDouble,
                    categoryName = currentState.category.ifBlank { "Uncategorized" },
                    note = currentState.note,
                    date = Clock.System.now(),
                    type = currentState.type
                )
                
                if (currentState.id != null) {
                    repository.updateTransaction(transaction)
                } else {
                    repository.addTransaction(transaction)
                }
            }
        }
    }
}

