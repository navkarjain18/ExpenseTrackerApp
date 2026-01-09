package org.example.expenses.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.expenses.data.repository.SettingsRepository

data class SettingsState(
    val budget: String = "",
    val currency: String = "$"
)

class SettingsViewModel(
    private val repository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getBudget().collectLatest { budget ->
                _state.update { it.copy(budget = budget.toString()) }
            }
        }
        viewModelScope.launch {
            repository.getCurrency().collectLatest { currency ->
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
                repository.setBudget(amount)
            }
        }
    }

    fun onCurrencyChange(symbol: String) {
        viewModelScope.launch {
            repository.setCurrency(symbol)
            // State updates via Flow
        }
    }
}
