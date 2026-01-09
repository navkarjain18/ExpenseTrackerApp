package org.example.expenses.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import org.example.expenses.data.local.entity.SettingsEntity

@Dao
interface SettingsDao {
    @Query("SELECT * FROM user_settings WHERE `key` = :key")
    fun getSetting(key: String): Flow<SettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(setting: SettingsEntity)
}
