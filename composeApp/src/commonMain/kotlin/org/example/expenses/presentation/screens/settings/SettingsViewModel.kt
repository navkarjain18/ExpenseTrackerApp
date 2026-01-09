package org.example.expenses.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.expenses.domain.usecase.ManageBudgetUseCase
import org.example.expenses.domain.usecase.ManageCurrencyUseCase

import org.example.expenses.domain.usecase.SeedDataUseCase
import org.example.expenses.domain.usecase.DeleteAllTransactionsUseCase

/**
 * State for Settings Screen.
 */
data class SettingsState(
    val budget: String = "",
    val currency: String = "$"
)

/**
 * ViewModel for User Settings.
 */
class SettingsViewModel(
    private val manageBudgetUseCase: ManageBudgetUseCase,
    private val manageCurrencyUseCase: ManageCurrencyUseCase,
    private val seedDataUseCase: SeedDataUseCase,
    private val deleteAllTransactionsUseCase: DeleteAllTransactionsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            manageBudgetUseCase.getBudget().collectLatest { budget ->
                _state.update { it.copy(budget = budget.toString()) }
            }
        }
        viewModelScope.launch {
            manageCurrencyUseCase.getCurrency().collectLatest { currency ->
                _state.update { it.copy(currency = currency) }
            }
        }
    }

    fun onBudgetChange(value: String) {
        _state.update { it.copy(budget = value) }
    }

    fun saveBudget() {
        val amount = _state.value.budget.toDoubleOrNull()
        if (amount != null && amount > 0) {
            viewModelScope.launch {
                manageBudgetUseCase.setBudget(amount)
            }
        }
    }

    fun onCurrencyChange(symbol: String) {
        viewModelScope.launch {
            manageCurrencyUseCase.setCurrency(symbol)
            // State updates via Flow
        }
    }

    fun generateSampleData() {
        viewModelScope.launch {
            seedDataUseCase()
        }
    }

    fun resetData() {
        viewModelScope.launch {
            deleteAllTransactionsUseCase()
        }
    }
}
