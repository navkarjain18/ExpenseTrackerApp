package org.example.expenses.presentation.screens.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.example.expenses.domain.model.Transaction
import org.example.expenses.presentation.components.NeonDeleteDialog
import org.example.expenses.presentation.components.NeonScreenHeader
import org.example.expenses.presentation.components.NeonTransactionItem
import org.example.expenses.presentation.theme.NeonColors
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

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
    val currency by viewModel.currency.collectAsState()
    var transactionToDelete by remember { mutableStateOf<Transaction?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    NeonScreenHeader(
                        title = "All Transactions",
                        onBackClick = null
                    )
                }

                items(transactions, key = { it.id }) { transaction ->
                     SwipeableTransactionItem(
                        transaction = transaction,
                        currency = currency,
                        onEdit = { onNavigateToEdit(transaction.id) },
                        onDeleteRequest = { transactionToDelete = transaction }
                    )
                }
            }
            
            if (transactionToDelete != null) {
                NeonDeleteDialog(
                    onConfirm = {
                        transactionToDelete?.let { viewModel.deleteTransaction(it) }
                        transactionToDelete = null
                    },
                    onDismiss = { transactionToDelete = null }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableTransactionItem(
    transaction: Transaction,
    currency: String,
    onEdit: () -> Unit,
    onDeleteRequest: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = {
            if (it == SwipeToDismissBoxValue.EndToStart) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onDeleteRequest()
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
        // Calculate color based on swipe state
        val dismissDirection = dismissState.dismissDirection
        val itemColor = if (dismissDirection == SwipeToDismissBoxValue.EndToStart)
            Color.Red.copy(alpha = 0.5f)
        else
            NeonColors.SurfaceGlass

        NeonTransactionItem(
            transaction = transaction,
            currencySymbol = currency,
            onEditClick = onEdit,
            backgroundColor = itemColor
        )
    }
}
