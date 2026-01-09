package org.example.expenses.presentation.screens.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.datetime.atStartOfDayIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import org.example.expenses.domain.repository.CategorySpending
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlinx.datetime.minus
import org.example.expenses.domain.usecase.GetSpendingByCategoryUseCase
import org.example.expenses.domain.usecase.ManageCurrencyUseCase

enum class TimeRange(val label: String) {
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month"),
    ALL_TIME("All Time")
}

/**
 * ViewModel for Analytics Screen.
 * Aggregates spending data by category over selected time ranges.
 */
class AnalyticsViewModel(
    private val getSpendingByCategoryUseCase: GetSpendingByCategoryUseCase,
    private val manageCurrencyUseCase: ManageCurrencyUseCase
) : ViewModel() {

    private val _selectedRange = MutableStateFlow(TimeRange.ALL_TIME)
    val selectedRange: StateFlow<TimeRange> = _selectedRange.asStateFlow()

    val currency = manageCurrencyUseCase.getCurrency()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "$") // Default to $ until loaded

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val spendingByCategory: StateFlow<List<CategorySpending>> = _selectedRange
        .flatMapLatest { range ->
            val now = Clock.System.now()
            val timeZone = TimeZone.currentSystemDefault()
            val today = now.toLocalDateTime(timeZone).date
            
            when (range) {
                TimeRange.ALL_TIME -> getSpendingByCategoryUseCase()
                TimeRange.THIS_MONTH -> {
                    val startOfMonth = kotlinx.datetime.LocalDate(today.year, today.month, 1)
                        .atStartOfDayIn(timeZone).toEpochMilliseconds()
                    val endOfMonth = now.toEpochMilliseconds() 
                    getSpendingByCategoryUseCase(startOfMonth, endOfMonth)
                }
                TimeRange.THIS_WEEK -> {
                    val daysToSubtract = today.dayOfWeek.ordinal
                    val startOfWeek = today.minus(daysToSubtract, kotlinx.datetime.DateTimeUnit.DAY)
                        .atStartOfDayIn(timeZone).toEpochMilliseconds()
                    val endOfWeek = now.toEpochMilliseconds()
                    getSpendingByCategoryUseCase(startOfWeek, endOfWeek)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onRangeSelected(range: TimeRange) {
        _selectedRange.value = range
    }
}
