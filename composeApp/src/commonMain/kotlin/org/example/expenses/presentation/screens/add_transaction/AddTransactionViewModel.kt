
package org.example.expenses.presentation.screens.add_transaction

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
import org.example.expenses.domain.usecase.AddTransactionUseCase
import org.example.expenses.domain.usecase.DeleteTransactionUseCase
import org.example.expenses.domain.usecase.GetTransactionByIdUseCase
import org.example.expenses.domain.usecase.ManageCurrencyUseCase
import org.example.expenses.domain.usecase.UpdateTransactionUseCase

/**
 * State class for Add/Edit Transaction screen.
 */
data class AddTransactionState(
    val id: Long? = null,
    val amount: String = "",
    val note: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val category: String = ""
)

/**
 * ViewModel for Add/Edit Transaction screen.
 * Handles validation and interacts with Domain UseCases.
 */
class AddTransactionViewModel(
    private val addTransactionUseCase: AddTransactionUseCase,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val getTransactionByIdUseCase: GetTransactionByIdUseCase,
    private val manageCurrencyUseCase: ManageCurrencyUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AddTransactionState())
    val state: StateFlow<AddTransactionState> = _state.asStateFlow()

    /**
     * User's preferred currency symbol.
     */
    val currency = manageCurrencyUseCase.getCurrency()

    /**
     * Loads a transaction for editing.
     */
    fun loadTransaction(id: Long) {
        viewModelScope.launch {
            getTransactionByIdUseCase(id)?.let { txn ->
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

    /**
     * Deletes the current transaction if it exists.
     */
    fun deleteTransaction(onSuccess: () -> Unit) {
        val id = state.value.id ?: return
        viewModelScope.launch {
            getTransactionByIdUseCase(id)?.let { transaction ->
                deleteTransactionUseCase(transaction)
                onSuccess()
            }
        }
    }

    /**
     * Saves or updates the transaction.
     */
    fun saveTransaction() {
        val currentState = _state.value
        val amountDouble = currentState.amount.toDoubleOrNull()
        if (amountDouble != null && amountDouble > 0) {
            viewModelScope.launch {
                val transaction = Transaction(
                    id = currentState.id ?: 0,
                    amount = amountDouble,
                    categoryName = currentState.category.ifBlank { "Uncategorized" },
                    note = currentState.note,
                    date = Clock.System.now(),
                    type = currentState.type
                )
                
                if (currentState.id != null) {
                    updateTransactionUseCase(transaction)
                } else {
                    addTransactionUseCase(transaction)
                }
            }
        }
    }
}

