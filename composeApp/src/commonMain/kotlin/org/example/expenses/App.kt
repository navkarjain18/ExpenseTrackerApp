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

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import org.example.expenses.presentation.components.NeonBackground
import org.example.expenses.presentation.screens.main.MainScreen

@Composable
fun App() {
    MaterialTheme {
        KoinContext {
            NeonBackground {
                val navController = rememberNavController()
                NavHost(
                    navController = navController, 
                    startDestination = Route.MainGraph,
                    enterTransition = { slideInHorizontally { it } + fadeIn() },
                    exitTransition = { slideOutHorizontally { -it } + fadeOut() },
                    popEnterTransition = { slideInHorizontally { -it } + fadeIn() },
                    popExitTransition = { slideOutHorizontally { it } + fadeOut() }
                ) {
                    composable<Route.MainGraph> {
                        MainScreen(rootNavController = navController)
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
}