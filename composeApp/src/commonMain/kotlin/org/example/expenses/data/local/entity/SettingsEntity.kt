package org.example.expenses.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_settings")
data class SettingsEntity(
    @PrimaryKey val key: String,
    val value: String
)
