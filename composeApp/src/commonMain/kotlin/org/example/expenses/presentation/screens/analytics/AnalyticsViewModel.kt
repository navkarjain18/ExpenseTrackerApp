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
import org.example.expenses.domain.usecase.GetDailySpendingUseCase
import org.example.expenses.domain.usecase.ManageCurrencyUseCase
import kotlinx.coroutines.flow.map

enum class TimeRange(val label: String) {
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month"),
    ALL_TIME("All Time")
}

class AnalyticsViewModel(
    private val getSpendingByCategoryUseCase: GetSpendingByCategoryUseCase,
    private val getDailySpendingUseCase: GetDailySpendingUseCase,
    private val manageCurrencyUseCase: ManageCurrencyUseCase
) : ViewModel() {

    private val _selectedRange = MutableStateFlow(TimeRange.ALL_TIME)
    val selectedRange: StateFlow<TimeRange> = _selectedRange.asStateFlow()

    val currency = manageCurrencyUseCase.getCurrency()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "$")

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val spendingByCategory: StateFlow<List<CategorySpending>> = _selectedRange
        .flatMapLatest { range ->
            val (start, end) = getRangeTimestamps(range)
            if (start == 0L && end == 0L) {
                 getSpendingByCategoryUseCase()
            } else {
                 getSpendingByCategoryUseCase(start, end)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val spendingTrend: StateFlow<List<org.example.expenses.domain.model.DailySpending>> = _selectedRange
        .flatMapLatest { range ->
            val (start, end) = getRangeTimestamps(range)
            if (range == TimeRange.ALL_TIME) {
                 val now = Clock.System.now()
                 val timeZone = TimeZone.currentSystemDefault()
                 val today = now.toLocalDateTime(timeZone).date
                 val start30 = today.minus(30, kotlinx.datetime.DateTimeUnit.DAY).atStartOfDayIn(timeZone).toEpochMilliseconds()
                 getDailySpendingUseCase(start30, now.toEpochMilliseconds())
            } else {
                 getDailySpendingUseCase(start, end)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun getRangeTimestamps(range: TimeRange): Pair<Long, Long> {
        val now = Clock.System.now()
        val timeZone = TimeZone.currentSystemDefault()
        val today = now.toLocalDateTime(timeZone).date
        
        return when (range) {
            TimeRange.ALL_TIME -> 0L to 0L
            TimeRange.THIS_MONTH -> {
                val startOfMonth = kotlinx.datetime.LocalDate(today.year, today.month, 1)
                    .atStartOfDayIn(timeZone).toEpochMilliseconds()
                startOfMonth to now.toEpochMilliseconds()
            }
            TimeRange.THIS_WEEK -> {
                val daysToSubtract = today.dayOfWeek.ordinal
                val startOfWeek = today.minus(daysToSubtract, kotlinx.datetime.DateTimeUnit.DAY)
                    .atStartOfDayIn(timeZone).toEpochMilliseconds()
                startOfWeek to now.toEpochMilliseconds()
            }
        }
    }

    fun onRangeSelected(range: TimeRange) {
        _selectedRange.value = range
    }
}
