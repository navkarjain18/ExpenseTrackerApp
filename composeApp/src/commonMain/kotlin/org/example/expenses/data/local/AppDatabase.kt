package org.example.expenses.data.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import org.example.expenses.data.local.dao.TransactionDao
import org.example.expenses.data.local.entity.TransactionEntity
import org.example.expenses.data.local.entity.SettingsEntity
import org.example.expenses.data.local.dao.SettingsDao

@Database(entities = [TransactionEntity::class, SettingsEntity::class], version = 2, exportSchema = false)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun settingsDao(): SettingsDao
}

// Needed for KMP Room instantiation
expect object AppDatabaseConstructor : androidx.room.RoomDatabaseConstructor<AppDatabase>
