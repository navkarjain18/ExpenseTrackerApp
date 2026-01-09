package org.example.expenses.presentation.analytics

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.expenses.presentation.components.GlassCard
import org.example.expenses.presentation.components.NeonBackground
import org.example.expenses.presentation.components.NeonCircularChart
import org.example.expenses.presentation.theme.NeonColors
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI

@OptIn(ExperimentalMaterial3Api::class, KoinExperimentalAPI::class)
@Composable
fun AnalyticsScreen(
    onNavigateBack: () -> Unit, // Kept for interface compatibility but unused in UI
    viewModel: AnalyticsViewModel = koinViewModel()
) {
    val spendingByCategory by viewModel.spendingByCategory.collectAsState()

    val currency by viewModel.currency.collectAsState()

    NeonBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Header
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp, bottom = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Analytics",
                            style = MaterialTheme.typography.titleLarge,
                            color = NeonColors.TextPrimary
                        )
                    }
                }

                // Time Range Selector
                item {
                    val selectedRange by viewModel.selectedRange.collectAsState()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(25.dp))
                            .background(NeonColors.SurfaceGlass)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        org.example.expenses.presentation.analytics.TimeRange.entries.forEach { range ->
                            val isSelected = selectedRange == range
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(21.dp))
                                    .background(if (isSelected) NeonColors.NeonCyan else Color.Transparent)
                                    .clickable { viewModel.onRangeSelected(range) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = range.label, // "This Week" etc
                                    color = if (isSelected) Color.Black else NeonColors.TextSecondary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                if (spendingByCategory.isNotEmpty()) {
                    item {
                        GlassCard {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text("Spending Distribution", color = NeonColors.TextSecondary)
                                // Calculate simple total
                                val total = spendingByCategory.sumOf { it.total }
                                NeonCircularChart(
                                    progress = 1f, 
                                    size = 180.dp, 
                                    centerText = "$currency${total.toInt()}",
                                    subText = "Total"
                                )
                            }
                        }
                    }

                    items(spendingByCategory) { item ->
                        GlassCard(cornerRadius = 12.dp) {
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
                                    "$currency${item.total}",
                                    color = NeonColors.NeonPink,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    
                    item {
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(100.dp))
                    }
                } else {
                    item {
                         Box(modifier = Modifier.height(300.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("No expenses yet", color = NeonColors.TextSecondary)
                        }
                    }
                }
            }
        }
    }
}


