package org.example.expenses.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.expenses.domain.model.TransactionType
import org.example.expenses.presentation.components.GlassCard
import org.example.expenses.presentation.components.NeonBackground
import org.example.expenses.presentation.components.NeonBottomBar
import org.example.expenses.presentation.components.NeonCircularChart
import org.example.expenses.presentation.components.NeonTransactionItem
import org.example.expenses.presentation.theme.NeonColors
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI

@OptIn(ExperimentalMaterial3Api::class, KoinExperimentalAPI::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onNavigateToAddTransaction: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToAllTransactions: () -> Unit,
    viewModel: HomeViewModel = koinViewModel()
) {
    val recentTransactions by viewModel.recentTransactions.collectAsState()
    val totalExpense by viewModel.totalExpense.collectAsState()
    val totalIncome by viewModel.totalIncome.collectAsState()
    val budget by viewModel.budget.collectAsState()
    val currency by viewModel.currency.collectAsState()

    org.example.expenses.presentation.components.NeonCircuitBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 50.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Welcome Back,", color = NeonColors.TextSecondary, fontSize = 14.sp)
                        Text("XPENSE AI", color = NeonColors.TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    }
                    IconButton(
                        onClick = {},
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(NeonColors.SurfaceGlass)
                            .border(1.dp, NeonColors.NeonCyan.copy(alpha = 0.3f), CircleShape)
                    ) {
                         Icon(Icons.Default.Person, contentDescription = "Profile", tint = NeonColors.NeonCyan)
                    }
                }
            }
        ) { innerPadding ->
                // Single Scrollable Column for Whole UI
                LazyColumn(
                    modifier = modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Mobile Spend Card (Hero)
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 32.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Monthly Spend", color = NeonColors.TextSecondary, fontSize = 14.sp)
                                    Text(
                                        "$currency${totalExpense ?: 0.0}",
                                        color = NeonColors.TextPrimary,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(NeonColors.NeonPurple.copy(alpha = 0.2f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("+12.5% vs last month", color = NeonColors.NeonPurple, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                
                                    // Calculate progress
                                    val monthlyBudget = budget
                                    val currentExpense = totalExpense ?: 0.0
                                    val rawProgress = (currentExpense / monthlyBudget).toFloat()
                                    val progress = rawProgress.coerceIn(0f, 1f)
                                    val percentage = (rawProgress * 100).toInt()

                                    NeonCircularChart(
                                        progress = progress, 
                                        size = 120.dp, 
                                        centerText = "$percentage%",
                                        subText = "of Limit"
                                    )
                            }
                        }
                    }
                    
                    // Widgets
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            org.example.expenses.presentation.components.BudgetCard(
                                budgetAmount = budget,
                                spentAmount = totalExpense ?: 0.0,
                                currencySymbol = currency,
                                modifier = Modifier.weight(1f)
                            )
                            org.example.expenses.presentation.components.DailyAverageCard(
                                dailyAverage = if (totalExpense != null) (totalExpense ?: 0.0) / 30.0 else 0.0, // Approximation or use current day
                                currencySymbol = currency,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Recent Transactions Header
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Transactions",
                                style = MaterialTheme.typography.titleLarge,
                                color = NeonColors.TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Transactions List Items
                    items(recentTransactions) { transaction ->
                        NeonTransactionItem(transaction = transaction, currencySymbol = currency)
                    }
                    
                    // Bottom Padding for Dock
                    item {
                        Spacer(modifier = Modifier.height(120.dp)) 
                    }
                }
                }
            }
        }

