package org.example.expenses.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import org.example.expenses.domain.model.Transaction
import org.example.expenses.domain.usecase.GetRecentTransactionsUseCase
import org.example.expenses.domain.usecase.GetTotalExpenseUseCase
import org.example.expenses.domain.usecase.GetTotalIncomeUseCase
import org.example.expenses.domain.usecase.ManageBudgetUseCase
import org.example.expenses.domain.usecase.ManageCurrencyUseCase

/**
 * ViewModel for the Home visualization screen.
 * Follows Clean Architecture by interacting with Domain UseCases.
 *
 * @property getRecentTransactionsUseCase UseCase to fetch recent transactions.
 * @property getTotalExpenseUseCase UseCase to fetch total expense.
 * @property getTotalIncomeUseCase UseCase to fetch total income.
 * @property manageBudgetUseCase UseCase to manage user budget.
 * @property manageCurrencyUseCase UseCase to manage user currency preference.
 */
class HomeViewModel(
    private val getRecentTransactionsUseCase: GetRecentTransactionsUseCase,
    private val getTotalExpenseUseCase: GetTotalExpenseUseCase,
    private val getTotalIncomeUseCase: GetTotalIncomeUseCase,
    private val manageBudgetUseCase: ManageBudgetUseCase,
    private val manageCurrencyUseCase: ManageCurrencyUseCase
) : ViewModel() {

    /**
     * Recent transactions list, limited to 5 items for the dashboard.
     */
    val recentTransactions: StateFlow<List<Transaction>> = getRecentTransactionsUseCase(5)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Total calculated expense.
     */
    val totalExpense: StateFlow<Double> = getTotalExpenseUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    /**
     * Total calculated income.
     */
    val totalIncome: StateFlow<Double> = getTotalIncomeUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
        
    /**
     * User defined monthly budget.
     */
    val budget: StateFlow<Double> = manageBudgetUseCase.getBudget()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 5000.0)
        
    /**
     * Selected Currency Symbol (e.g. $, ₹).
     */
    val currency: StateFlow<String> = manageCurrencyUseCase.getCurrency()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "$")
}
