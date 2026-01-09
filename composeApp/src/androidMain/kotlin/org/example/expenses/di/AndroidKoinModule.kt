package org.example.expenses.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import org.example.expenses.data.local.AppDatabase
import org.koin.dsl.module

actual val platformModule = module {
    single<RoomDatabase.Builder<AppDatabase>> {
        val context = get<Context>()
        val dbFile = context.getDatabasePath("expenses.db")
        Room.databaseBuilder<AppDatabase>(
            context = context,
            name = dbFile.absolutePath
        ).fallbackToDestructiveMigration(true)
    }
}
