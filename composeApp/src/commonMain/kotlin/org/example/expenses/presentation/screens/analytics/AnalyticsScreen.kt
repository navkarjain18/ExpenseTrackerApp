package org.example.expenses.presentation.screens.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush.Companion.horizontalGradient
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.expenses.domain.model.CategorySpending
import org.example.expenses.presentation.components.DailyAverageCard
import org.example.expenses.presentation.components.GlassCard
import org.example.expenses.presentation.components.NeonPieChart
import org.example.expenses.presentation.components.NeonScreenHeader
import org.example.expenses.presentation.theme.NeonColors
import org.example.expenses.presentation.util.formatCurrency
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI

/**
 * Analytics Screen displaying spending breakdown.
 *
 * @param onNavigateBack Action to navigate back.
 * @param viewModel Injected AnalyticsViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class, KoinExperimentalAPI::class)
@Composable
fun AnalyticsScreen(
    onNavigateBack: () -> Unit,
    viewModel: AnalyticsViewModel = koinViewModel()
) {
    val spendingByCategory by viewModel.spendingByCategory.collectAsState()

    val currency by viewModel.currency.collectAsState()
    val spendingTrend by viewModel.spendingTrend.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            item {
                NeonScreenHeader(
                    title = "Analytics",
                    onBackClick = null
                )
            }


            item {
                val selectedRange by viewModel.selectedRange.collectAsState()
                TimeRangeSelector(
                    selectedRange = selectedRange,
                    onRangeSelected = viewModel::onRangeSelected
                )
            }


            if (spendingTrend.isNotEmpty()) {
                item {
                    GlassCard {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("Spending Trend", color = NeonColors.TextSecondary)
                            org.example.expenses.presentation.components.NeonBarChart(
                                data = spendingTrend,
                                modifier = Modifier.fillMaxWidth().height(180.dp)
                            )
                        }
                    }
                }


                item {
                    val avg = if (spendingTrend.isNotEmpty()) spendingTrend.map { it.amount }
                        .average() else 0.0
                    DailyAverageCard(
                        dailyAverage = avg,
                        currencySymbol = currency,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (spendingByCategory.isNotEmpty()) {
                item {
                    val total = spendingByCategory.sumOf { it.total }
                    GlassCard {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("Spending Distribution", color = NeonColors.TextSecondary)
                            NeonPieChart(
                                data = spendingByCategory,
                                total = total,
                                currency = currency,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                items(spendingByCategory) { item ->
                    CategorySpendingItem(
                        item = item,
                        currency = currency
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(100.dp))
                }
            } else {
                item {
                    Box(
                        modifier = Modifier.height(300.dp).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No expenses yet", color = NeonColors.TextSecondary)
                    }
                }
            }
        }
    }
}


@Composable
private fun TimeRangeSelector(
    selectedRange: TimeRange,
    onRangeSelected: (TimeRange) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(25.dp))
            .background(NeonColors.SurfaceGlass)
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        TimeRange.entries.forEach { range ->
            val isSelected = selectedRange == range
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(21.dp))
                    .background(if (isSelected) NeonColors.NeonCyan else Color.Transparent)
                    .clickable { onRangeSelected(range) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = range.label,
                    color = if (isSelected) Color.Black else NeonColors.TextSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}


@Composable
private fun CategorySpendingItem(
    item: CategorySpending,
    currency: String
) {
    GlassCard(cornerRadius = 12.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    item.categoryName,
                    color = NeonColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    item.total.formatCurrency(currency),
                    color = NeonColors.NeonPink,
                    fontWeight = FontWeight.Bold
                )
            }


            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        brush = horizontalGradient(
                            colors = listOf(NeonColors.NeonPurple, NeonColors.NeonCyan)
                        )
                    )
            )
        }
    }
}


