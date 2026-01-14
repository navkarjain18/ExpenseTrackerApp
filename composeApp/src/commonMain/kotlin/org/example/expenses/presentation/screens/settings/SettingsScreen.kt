package org.example.expenses.presentation.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.expenses.presentation.components.GlassCard
import org.example.expenses.presentation.components.NeonDeleteDialog
import org.example.expenses.presentation.theme.NeonColors
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI

/**
 * Settings Screen for managing Budget and Currency.
 *
 * @param viewModel Injected SettingsViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class, KoinExperimentalAPI::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showResetDialog by remember { mutableStateOf(false) }
    val currencies = listOf("$", "€", "₹", "£", "¥")

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    org.example.expenses.presentation.components.NeonScreenHeader(
                        title = "Settings"
                    )
                }


                item {
                    SettingsBudgetSection(
                        budget = state.budget,
                        currency = state.currency,
                        onBudgetChange = viewModel::onBudgetChange,
                        onSave = viewModel::saveBudget
                    )
                }


                item {
                    SettingsCurrencySection(
                        selectedCurrency = state.currency,
                        currencies = currencies,
                        onCurrencySelected = viewModel::onCurrencyChange
                    )
                }


                item {
                    SettingsDataManagementSection(
                        onResetData = { showResetDialog = true },
                        onGenerateSampleData = viewModel::generateSampleData
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }

        if (showResetDialog) {
            NeonDeleteDialog(
                title = "Reset All Data?",
                text = "This will permanently delete all your transactions. This action cannot be undone.",
                onConfirm = {
                    viewModel.resetData()
                    showResetDialog = false
                },
                onDismiss = { showResetDialog = false }
            )
        }
    }
}

@Composable
private fun SettingsBudgetSection(
    budget: String,
    currency: String,
    onBudgetChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Text(
        "Monthly Budget",
        color = NeonColors.TextSecondary,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(bottom = 8.dp)
    )
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(
                value = budget,
                onValueChange = onBudgetChange,
                label = { Text("Budget Amount", color = NeonColors.TextSecondary) },
                prefix = { Text(currency, color = NeonColors.NeonCyan) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonColors.NeonCyan,
                    unfocusedBorderColor = NeonColors.TextSecondary,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonColors.NeonCyan,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Budget", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SettingsCurrencySection(
    selectedCurrency: String,
    currencies: List<String>,
    onCurrencySelected: (String) -> Unit
) {
    Text(
        "Currency",
        color = NeonColors.TextSecondary,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(bottom = 8.dp)
    )
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            currencies.forEach { currency ->
                val isSelected = selectedCurrency == currency
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) NeonColors.NeonPurple else Color.Transparent)
                        .clickable { onCurrencySelected(currency) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = currency,
                        color = if (isSelected) Color.Black else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsDataManagementSection(
    onResetData: () -> Unit,
    onGenerateSampleData: () -> Unit
) {
    Text(
        "Data Management",
        color = NeonColors.TextSecondary,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(bottom = 8.dp)
    )
    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = onGenerateSampleData,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonColors.NeonPurple.copy(alpha = 0.2f),
                    contentColor = NeonColors.NeonPurple
                ),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    NeonColors.NeonPurple.copy(alpha = 0.5f)
                )
            ) {
                Text("Generate Sample Data", fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onResetData,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonColors.NeonPink.copy(alpha = 0.2f),
                    contentColor = NeonColors.NeonPink
                ),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, NeonColors.NeonPink.copy(alpha = 0.5f))
            ) {
                Text("Reset All Data", fontWeight = FontWeight.Bold)
            }
        }
    }
}
