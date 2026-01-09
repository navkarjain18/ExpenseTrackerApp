package org.example.expenses.presentation.screens.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import org.example.expenses.presentation.screens.analytics.AnalyticsScreen
import org.example.expenses.presentation.components.NeonBottomBar
import org.example.expenses.presentation.components.NeonCircuitBackground
import org.example.expenses.presentation.screens.home.HomeScreen
import org.example.expenses.presentation.screens.list.TransactionListScreen
import org.example.expenses.presentation.navigation.Route

@Composable
fun MainScreen(
    rootNavController: NavHostController, 
) {
    val tabNavController = rememberNavController()
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NeonCircuitBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            // Content Layer
            NavHost(
                navController = tabNavController, 
                startDestination = Route.Home,
                modifier = Modifier.fillMaxSize(),
                enterTransition = { androidx.compose.animation.fadeIn() + androidx.compose.animation.slideInHorizontally { it / 2 } },
                exitTransition = { androidx.compose.animation.fadeOut() + androidx.compose.animation.slideOutHorizontally { -it / 2 } },
                popEnterTransition = { androidx.compose.animation.fadeIn() + androidx.compose.animation.slideInHorizontally { -it / 2 } },
                popExitTransition = { androidx.compose.animation.fadeOut() + androidx.compose.animation.slideOutHorizontally { it / 2 } }
            ) {
                composable<Route.Home> {
                   HomeScreen(
                       onNavigateToAddTransaction = { rootNavController.navigate(Route.AddTransaction()) },
                       onNavigateToEdit = { id -> rootNavController.navigate(Route.AddTransaction(id)) },
                       onNavigateToAnalytics = { 
                           tabNavController.navigate(Route.Analytics) {
                               launchSingleTop = true
                               restoreState = true
                           } 
                       },
                       onNavigateToAllTransactions = { 
                           tabNavController.navigate(Route.TransactionList) {
                               launchSingleTop = true
                               restoreState = true
                           } 
                       }
                   )
                }
                composable<Route.Analytics> {
                    AnalyticsScreen(
                        onNavigateBack = { tabNavController.popBackStack() }
                    )
                }
                composable<Route.TransactionList> {
                    TransactionListScreen(
                        onNavigateBack = { tabNavController.popBackStack() },
                        onNavigateToEdit = { transactionId ->
                            rootNavController.navigate(Route.AddTransaction(transactionId))
                        }
                    )
                }
                composable<Route.Settings> {
                    org.example.expenses.presentation.screens.settings.SettingsScreen()
                }
            }

            // Bottom Navigation Dock (Floating Layer)
            NeonBottomBar(
                currentRoute = currentRoute,
                onNavigateHome = { 
                    tabNavController.navigate(Route.Home) { 
                        popUpTo(Route.Home) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    } 
                }, 
                onNavigateAnalytics = { 
                    tabNavController.navigate(Route.Analytics) { 
                        launchSingleTop = true
                        restoreState = true
                        popUpTo(Route.Home) { saveState = true }
                    } 
                },
                onNavigateWallet = { 
                    tabNavController.navigate(Route.TransactionList) { 
                        launchSingleTop = true
                        restoreState = true
                        popUpTo(Route.Home) { saveState = true }
                    } 
                },
                onNavigateSettings = { 
                    tabNavController.navigate(Route.Settings) {
                        launchSingleTop = true
                        restoreState = true
                        popUpTo(Route.Home) { saveState = true }
                    }
                },
                onNavigateAdd = { rootNavController.navigate(Route.AddTransaction()) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
