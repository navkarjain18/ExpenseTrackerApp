package org.example.expenses.presentation.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.datetime.atStartOfDayIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import org.example.expenses.domain.repository.CategorySpending
import org.example.expenses.domain.repository.TransactionRepository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.minus

enum class TimeRange(val label: String) {
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month"),
    ALL_TIME("All Time")
}

class AnalyticsViewModel(
    private val repository: TransactionRepository,
    private val settingsRepository: org.example.expenses.data.repository.SettingsRepository
) : ViewModel() {

    private val _selectedRange = MutableStateFlow(TimeRange.ALL_TIME)
    val selectedRange: StateFlow<TimeRange> = _selectedRange.asStateFlow()

    val currency = settingsRepository.getCurrency()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "$") // Default to $ until loaded

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val spendingByCategory: StateFlow<List<CategorySpending>> = _selectedRange
        .flatMapLatest { range ->
            val now = Clock.System.now()
            val timeZone = TimeZone.currentSystemDefault()
            val today = now.toLocalDateTime(timeZone).date
            
            when (range) {
                TimeRange.ALL_TIME -> repository.getSpendingByCategory()
                TimeRange.THIS_MONTH -> {
                    val startOfMonth = kotlinx.datetime.LocalDate(today.year, today.month, 1)
                        .atStartOfDayIn(timeZone).toEpochMilliseconds()
                    // End of month is effectively start of next month minus 1 ms, or just use a far future date if simple
                    // Actually, simpler to just filter >= startOfMonth
                    val endOfMonth = now.toEpochMilliseconds() // Up to now
                    repository.getSpendingByCategory(startOfMonth, endOfMonth)
                }
                TimeRange.THIS_WEEK -> {
                    // Simple week start (assuming Monday)
                    val daysToSubtract = today.dayOfWeek.ordinal
                    val startOfWeek = today.minus(daysToSubtract, kotlinx.datetime.DateTimeUnit.DAY)
                        .atStartOfDayIn(timeZone).toEpochMilliseconds()
                    val endOfWeek = now.toEpochMilliseconds()
                    repository.getSpendingByCategory(startOfWeek, endOfWeek)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onRangeSelected(range: TimeRange) {
        _selectedRange.value = range
    }
}
