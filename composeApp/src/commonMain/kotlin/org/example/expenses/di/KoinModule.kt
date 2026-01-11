package org.example.expenses.di

import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.core.module.dsl.viewModel
import org.example.expenses.data.local.AppDatabase
import org.example.expenses.data.repository.TransactionRepositoryImpl
import org.example.expenses.domain.repository.TransactionRepository
import org.example.expenses.presentation.screens.home.HomeViewModel
import org.example.expenses.presentation.screens.add_transaction.AddTransactionViewModel
import org.example.expenses.presentation.screens.analytics.AnalyticsViewModel
import org.example.expenses.presentation.screens.list.TransactionListViewModel
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

expect val platformModule: Module

val sharedModule = module {
    single<AppDatabase> { 
        get<androidx.room.RoomDatabase.Builder<AppDatabase>>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build() 
    }
    single { get<AppDatabase>().transactionDao() }
    single { get<AppDatabase>().settingsDao() }
    single<TransactionRepository> { TransactionRepositoryImpl(get()) }
    single<org.example.expenses.domain.repository.SettingsRepository> { org.example.expenses.data.repository.SettingsRepositoryImpl(get()) }
    
    // UseCases - Domain Layer
    single { org.example.expenses.domain.usecase.GetAllTransactionsUseCase(get()) }
    single { org.example.expenses.domain.usecase.GetRecentTransactionsUseCase(get()) }
    single { org.example.expenses.domain.usecase.AddTransactionUseCase(get()) }
    single { org.example.expenses.domain.usecase.UpdateTransactionUseCase(get()) }
    single { org.example.expenses.domain.usecase.DeleteTransactionUseCase(get()) }
    single { org.example.expenses.domain.usecase.GetTransactionByIdUseCase(get()) }
    single { org.example.expenses.domain.usecase.GetTotalExpenseUseCase(get()) }
    single { org.example.expenses.domain.usecase.GetTotalIncomeUseCase(get()) }
    single { org.example.expenses.domain.usecase.GetSpendingByCategoryUseCase(get()) }
    single { org.example.expenses.domain.usecase.ManageBudgetUseCase(get()) }
    single { org.example.expenses.domain.usecase.ManageCurrencyUseCase(get()) }
    single { org.example.expenses.domain.usecase.GetDailySpendingUseCase(get()) }
    single { org.example.expenses.domain.usecase.SeedDataUseCase(get()) }
    single { org.example.expenses.domain.usecase.DeleteAllTransactionsUseCase(get()) }
    
    // ViewModels
    // Note: We will update ViewModels to inject these UseCases in the next steps.
    viewModel { HomeViewModel(get(), get(), get(), get(), get()) }
    viewModel { AddTransactionViewModel(get(), get(), get(), get(), get()) }
    viewModel { AnalyticsViewModel(get(), get(), get()) }
    viewModel { TransactionListViewModel(get(), get(), get()) }
    viewModel { org.example.expenses.presentation.screens.settings.SettingsViewModel(get(), get(), get(), get()) }
}

fun initKoin(config: (org.koin.core.KoinApplication.() -> Unit)? = null) {
    org.koin.core.context.startKoin {
        config?.invoke(this)
        modules(sharedModule, platformModule)
    }
}
