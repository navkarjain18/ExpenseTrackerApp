package org.example.expenses.presentation.add_transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import org.example.expenses.presentation.theme.NeonColors
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI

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

    LaunchedEffect(transactionId) {
        if (transactionId != null) {
            viewModel.loadTransaction(transactionId)
        }
    }

    NeonBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
                TopAppBar(
                    title = { Text(if (transactionId != null) "Edit Transaction" else "Add Transaction", color = NeonColors.TextPrimary) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        if (transactionId != null) {
                            IconButton(onClick = { 
                                showDeleteDialog = true
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = NeonColors.NeonPink
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                // 2. Type Selector (Segmented Control)
                // 2. Type Selector Removed (Expense Only)
                // item { ... }

                // 3. Amount Display
                item {
                     Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Amount", color = NeonColors.TextSecondary, fontSize = 14.sp)
                        OutlinedTextField(
                            value = state.amount,
                            onValueChange = { viewModel.onAmountChange(it) },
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

                // 4. Category Picker
                item {
                    CategoryPicker(
                        selectedCategory = state.category,
                        onCategorySelected = { viewModel.onCategoryChange(it) }
                    )
                }

                // 5. Note Input
                item {
                    GlassCard {
                        OutlinedTextField(
                            value = state.note,
                            onValueChange = { viewModel.onNoteChange(it) },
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
            }
            
            // 6. Save Button (Floating at bottom)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .imePadding() // Adjust for keyboard
            ) {
                 Button(
                    onClick = {
                        viewModel.saveTransaction()
                        onNavigateBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = state.amount.isNotBlank() && state.category.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor =  if (state.type == TransactionType.EXPENSE) NeonColors.NeonPink else NeonColors.NeonGreen,
                        contentColor = Color.Black,
                        disabledContainerColor = NeonColors.SurfaceGlass,
                        disabledContentColor = NeonColors.TextSecondary
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Save", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Delete Transaction?", color = NeonColors.TextPrimary) },
                    text = { Text("Are you sure you want to delete this transaction?", color = NeonColors.TextSecondary) },
                    confirmButton = {
                        TextButton(onClick = { 
                            showDeleteDialog = false
                            viewModel.deleteTransaction { onNavigateBack() }
                        }) {
                            Text("Delete", color = NeonColors.NeonPink)
                        }
                    },
                    dismissButton = {
                         TextButton(onClick = { showDeleteDialog = false }) {
                            Text("Cancel", color = NeonColors.NeonCyan)
                        }
                    },
                    containerColor = NeonColors.Surface,
                    textContentColor = NeonColors.TextSecondary,
                    titleContentColor = NeonColors.TextPrimary
                )
            }
        }
    }
}
