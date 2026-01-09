package org.example.expenses

import android.app.Application
import org.example.expenses.di.initKoin
import org.koin.android.ext.koin.androidContext

class ExpensesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@ExpensesApplication)
        }
    }
}
