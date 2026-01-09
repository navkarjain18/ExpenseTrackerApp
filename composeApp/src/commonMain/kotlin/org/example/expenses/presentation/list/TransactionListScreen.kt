package org.example.expenses.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.expenses.presentation.components.NeonTransactionItem
import org.example.expenses.presentation.theme.NeonColors
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI

import androidx.compose.ui.graphics.Color
import org.example.expenses.presentation.components.NeonBackground

// ... imports

@OptIn(ExperimentalMaterial3Api::class, KoinExperimentalAPI::class)
@Composable
fun TransactionListScreen(
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Long) -> Unit,
    viewModel: TransactionListViewModel = koinViewModel()
) {
    val transactions by viewModel.transactions.collectAsState()
    var showDeleteDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<org.example.expenses.domain.model.Transaction?>(null) }

    NeonBackground {
        Scaffold(
            // ... (keep existing topbar)
            containerColor = Color.Transparent,
            topBar = {
            TopAppBar(
                title = { Text("All Transactions", color = NeonColors.TextPrimary) },
                navigationIcon = {},
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NeonColors.Background)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(transactions, key = { it.id }) { transaction ->
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = {
                            if (it == SwipeToDismissBoxValue.EndToStart) {
                                showDeleteDialog = transaction
                                false // Don't dismiss immediately, wait for dialog
                            } else {
                                false
                            }
                        }
                    )

                    SwipeToDismissBox(
                        state = dismissState,
                        backgroundContent = {
                            val color = Color.Red.copy(alpha = 0.8f) // Red for delete
                            // Only show if swiping (simplistic check or just rely on Z-order if content was opaque, 
                            // but content is glass. So we must ensure it's not visible by default)
                            // Actually, if we just clip the background it helps, but transparency is the main issue.
                            // Let's modify the background color alpha based on progress if possible, 
                            // or just accept that "Glass" implies see-through. 
                            // User said "Amount overlapping delete icon", which strongly implies see-through.
                            // FIX: Fade in the delete icon based on progress.
                            
                            val alpha = if (dismissState.progress > 0.1f) 1f else 0f
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(color.copy(alpha = if (dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart) 0.8f * alpha else 0f))
                                    .padding(end = 24.dp), // Align icon with some padding
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = Color.White.copy(alpha = alpha)
                                )
                            }
                        },
                    ) {
                        val currency by viewModel.currency.collectAsState()
                        NeonTransactionItem(
                             transaction = transaction,
                             currencySymbol = currency, 
                             onClick = { onNavigateToEdit(transaction.id) }
                        )
                    }
                }
            }
            
            if (showDeleteDialog != null) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = null },
                    title = { Text("Delete Transaction?", color = NeonColors.TextPrimary) },
                    text = { Text("Are you sure you want to delete this transaction?", color = NeonColors.TextSecondary) },
                    confirmButton = {
                        TextButton(onClick = { 
                             showDeleteDialog?.let { viewModel.deleteTransaction(it) }
                             showDeleteDialog = null
                        }) {
                            Text("Delete", color = NeonColors.NeonPink)
                        }
                    },
                    dismissButton = {
                         TextButton(onClick = { showDeleteDialog = null }) {
                            Text("Cancel", color = NeonColors.NeonCyan)
                        }
                    },
                    containerColor = NeonColors.SurfaceGlass,
                    textContentColor = NeonColors.TextSecondary,
                    titleContentColor = NeonColors.TextPrimary
                )
            }
        }
        }
    }
}
