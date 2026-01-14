package org.example.expenses.presentation.screens.add_transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.expenses.domain.model.TransactionType
import org.example.expenses.presentation.components.CategoryPicker
import org.example.expenses.presentation.components.GlassCard
import org.example.expenses.presentation.components.NeonBackground
import org.example.expenses.presentation.components.NeonDeleteDialog
import org.example.expenses.presentation.components.NeonScreenHeader
import org.example.expenses.presentation.components.NeonSuccessOverlay
import org.example.expenses.presentation.theme.NeonColors
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI

/**
 * Screen for Adding or Editing a transaction.
 *
 * @param transactionId ID of transaction to edit, or null for new.
 * @param onNavigateBack Action to go back.
 * @param viewModel Injected VM.
 */
@OptIn(ExperimentalMaterial3Api::class, KoinExperimentalAPI::class)
@Composable
fun AddTransactionScreen(
    transactionId: Long? = null,
    onNavigateBack: () -> Unit,
    viewModel: AddTransactionViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val currency by viewModel.currency.collectAsState(initial = "$")
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    var hasNavigatedBack by remember { mutableStateOf(false) }

    fun safeNavigateBack() {
        if (!hasNavigatedBack) {
            hasNavigatedBack = true
            onNavigateBack()
        }
    }

    LaunchedEffect(transactionId) {
        if (transactionId != null) {
            viewModel.loadTransaction(transactionId)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 16.dp) // Safety padding
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                item {
                    NeonScreenHeader(
                        title = if (transactionId != null) "Edit Transaction" else "Add Transaction",
                        onBackClick = { safeNavigateBack() },
                        actionIcon = if (transactionId != null) Icons.Default.Delete else null,
                        onActionClick = if (transactionId != null) { { showDeleteDialog = true } } else null,
                        modifier = Modifier.padding(horizontal = 8.dp) // Header already has some padding
                    )
                }

                item {
                    TransactionAmountInput(
                        amount = state.amount,
                        currency = currency,
                        onAmountChange = viewModel::onAmountChange,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }

                item {
                    CategoryPicker(
                        selectedCategory = state.category,
                        onCategorySelected = { viewModel.onCategoryChange(it) }
                    )
                }

                item {
                    TransactionNoteInput(
                        note = state.note,
                        onNoteChange = viewModel::onNoteChange,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .navigationBarsPadding()
                    .imePadding() // Adjust for keyboard
            ) {
                TransactionSaveButton(
                    isEnabled = state.amount.isNotBlank() && state.category.isNotBlank(),
                    type = state.type,
                    onClick = {
                        viewModel.saveTransaction()
                        showSuccessDialog = true
                    }
                )
            }

            if (showDeleteDialog) {
                NeonDeleteDialog(
                    onConfirm = {
                        showDeleteDialog = false
                        viewModel.deleteTransaction { safeNavigateBack() }
                    },
                    onDismiss = { showDeleteDialog = false }
                )
            }

            if (showSuccessDialog) {
               NeonSuccessOverlay(
                   onDismiss = {
                       showSuccessDialog = false
                       safeNavigateBack()
                   }
               )
            }
        }
    }
}

@Composable
private fun TransactionAmountInput(
    amount: String,
    currency: String,
    onAmountChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
     Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text("Amount", color = NeonColors.TextSecondary, fontSize = 14.sp)
        OutlinedTextField(
            value = amount,
            onValueChange = onAmountChange,
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = NeonColors.NeonCyan,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent
            ),
            placeholder = { 
                Text(
                    "${currency}0", 
                    fontSize = 48.sp, 
                    fontWeight = FontWeight.Bold, 
                    color = Color.White.copy(alpha = 0.3f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                ) 
            },
            singleLine = true
        )
    }
}

@Composable
private fun TransactionNoteInput(
    note: String,
    onNoteChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier) {
        OutlinedTextField(
            value = note,
            onValueChange = onNoteChange,
            placeholder = { Text("Add a note...", color = NeonColors.TextSecondary) },
            modifier = Modifier.fillMaxWidth(),
             colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = NeonColors.NeonCyan,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun TransactionSaveButton(
    isEnabled: Boolean,
    type: TransactionType,
    onClick: () -> Unit
) {
     Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        enabled = isEnabled,
        colors = ButtonDefaults.buttonColors(
            containerColor =  if (type == TransactionType.EXPENSE) NeonColors.NeonPink else NeonColors.NeonGreen,
            contentColor = Color.Black,
            disabledContainerColor = NeonColors.SurfaceGlass,
            disabledContentColor = NeonColors.TextSecondary
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text("Save", fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}
