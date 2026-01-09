package org.example.expenses.di

import androidx.room.Room
import androidx.room.RoomDatabase
import platform.Foundation.NSHomeDirectory
import org.example.expenses.data.local.AppDatabase
import org.example.expenses.data.local.AppDatabaseConstructor
import org.koin.dsl.module

actual val platformModule = module {
    single<RoomDatabase.Builder<AppDatabase>> {
        val dbFilePath = NSHomeDirectory() + "/expenses.db"
        Room.databaseBuilder<AppDatabase>(
            name = dbFilePath,
            factory = { AppDatabaseConstructor.initialize() }
        )
    }
}
