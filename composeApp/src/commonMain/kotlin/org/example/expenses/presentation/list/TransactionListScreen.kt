package org.example.expenses.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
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
import org.example.expenses.presentation.components.NeonDeleteDialog

/**
 * Screen displaying proper list of All Transactions.
 * Supports Swipe-to-Delete with confirmation dialog.
 *
 * @param onNavigateBack Action to go back.
 * @param onNavigateToEdit Action to edit a transaction.
 * @param viewModel Injected VM.
 */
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
                                // Transparent background as requested
                                Box(
                                    modifier = Modifier.fillMaxSize()
                                )
                        },
                    ) {
                        val currency by viewModel.currency.collectAsState()
                        // Calculate color based on swipe state
                        val dismissDirection = dismissState.dismissDirection
                        val itemColor = if (dismissDirection == SwipeToDismissBoxValue.EndToStart) 
                            Color.Red.copy(alpha = 0.5f) 
                        else 
                            NeonColors.SurfaceGlass
                            
                        NeonTransactionItem(
                             transaction = transaction,
                             currencySymbol = currency, 
                             onEditClick = { onNavigateToEdit(transaction.id) },
                             backgroundColor = itemColor
                        )
                    }
                }
            }
            
            if (showDeleteDialog != null) {
                org.example.expenses.presentation.components.NeonDeleteDialog(
                    onConfirm = {
                        showDeleteDialog?.let { viewModel.deleteTransaction(it) }
                        showDeleteDialog = null
                    },
                    onDismiss = { showDeleteDialog = null }
                )
            }
        }
        }
    }
}
