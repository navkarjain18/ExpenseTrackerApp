package org.example.expenses

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import org.example.expenses.presentation.screens.add_transaction.AddTransactionScreen
import org.example.expenses.presentation.navigation.Route
import org.koin.compose.KoinContext

@Composable
fun App() {
    MaterialTheme {
        KoinContext {
            val navController = rememberNavController()
            NavHost(navController = navController, startDestination = "main_graph") {
                composable("main_graph") {
                    org.example.expenses.presentation.screens.main.MainScreen(rootNavController = navController)
                }

                composable<Route.AddTransaction> { backStackEntry ->
                    val args = backStackEntry.toRoute<Route.AddTransaction>()
                    AddTransactionScreen(
                        transactionId = args.transactionId,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}