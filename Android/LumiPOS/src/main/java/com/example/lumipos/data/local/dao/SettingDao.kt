package com.example.lumipos.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.lumipos.data.local.entity.Setting

@Dao
interface SettingDao {
    @Query("SELECT * FROM settings ORDER BY `key`")
    fun getAll(): LiveData<List<Setting>>

    @Query("SELECT * FROM settings WHERE `key` = :key")
    fun getByKey(key: String): LiveData<Setting?>

    @Query("SELECT value FROM settings WHERE `key` = :key")
    suspend fun getValue(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(setting: Setting)

    @Query("DELETE FROM settings WHERE `key` = :key")
    suspend fun deleteByKey(key: String)
}
