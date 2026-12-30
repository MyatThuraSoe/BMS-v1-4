package com.example.lumipos.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.lumipos.data.local.entity.Return
import com.example.lumipos.data.local.entity.ReturnItem

@Dao
interface ReturnDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(returnEntity: Return): Long

    @Query("SELECT * FROM returns ORDER BY createdAt DESC")
    fun getAll(): LiveData<List<Return>>

    @Query("SELECT * FROM returns ORDER BY createdAt DESC")
    suspend fun getAllList(): List<Return>

    @Query("SELECT * FROM returns WHERE id = :id")
    suspend fun getById(id: Long): Return?

    @Query("SELECT * FROM returns WHERE saleId = :saleId ORDER BY createdAt DESC")
    suspend fun getBySaleId(saleId: Long): List<Return>
}

@Dao
interface ReturnItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ReturnItem>)

    @Query("SELECT * FROM return_items WHERE returnId = :returnId")
    suspend fun getByReturnId(returnId: Long): List<ReturnItem>

    @Query("SELECT * FROM return_items WHERE returnId IN (:returnIds)")
    suspend fun getByReturnIds(returnIds: List<Long>): List<ReturnItem>
}
