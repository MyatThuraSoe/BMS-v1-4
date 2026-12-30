package com.example.lumipos.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.lumipos.data.local.entity.ReceiptCustomization

@Dao
interface ReceiptCustomizationDao {
    @Query("SELECT * FROM receipt_customization WHERE id = 1")
    fun get(): LiveData<ReceiptCustomization?>

    @Query("SELECT * FROM receipt_customization WHERE id = 1")
    suspend fun getSync(): ReceiptCustomization?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(customization: ReceiptCustomization)
}
