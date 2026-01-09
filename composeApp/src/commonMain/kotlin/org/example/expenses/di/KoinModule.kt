package org.example.expenses.di

import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.core.module.dsl.viewModel
import org.example.expenses.data.local.AppDatabase
import org.example.expenses.data.repository.TransactionRepositoryImpl
import org.example.expenses.domain.repository.TransactionRepository
import org.example.expenses.presentation.home.HomeViewModel
import org.example.expenses.presentation.add_transaction.AddTransactionViewModel
import org.example.expenses.presentation.analytics.AnalyticsViewModel
import org.example.expenses.presentation.list.TransactionListViewModel

expect val platformModule: Module

val sharedModule = module {
    single<AppDatabase> { get<androidx.room.RoomDatabase.Builder<AppDatabase>>().build() }
    single { get<AppDatabase>().transactionDao() }
    single { get<AppDatabase>().settingsDao() }
    single<TransactionRepository> { TransactionRepositoryImpl(get()) }
    single<org.example.expenses.data.repository.SettingsRepository> { org.example.expenses.data.repository.SettingsRepositoryImpl(get()) }
    
    // ViewModels
    viewModel { HomeViewModel(get(), get()) }
    viewModel { AddTransactionViewModel(get(), get()) }
    viewModel { AnalyticsViewModel(get(), get()) }
    viewModel { TransactionListViewModel(get(), get()) }
    viewModel { org.example.expenses.presentation.settings.SettingsViewModel(get()) }
}

fun initKoin(config: (org.koin.core.KoinApplication.() -> Unit)? = null) {
    org.koin.core.context.startKoin {
        config?.invoke(this)
        modules(sharedModule, platformModule)
    }
}
