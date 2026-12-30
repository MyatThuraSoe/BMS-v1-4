package com.example.lumipos.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.lumipos.data.local.entity.HeldCart

@Dao
interface HeldCartDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(heldCart: HeldCart): Long

    @Query("SELECT * FROM held_carts ORDER BY heldAt DESC")
    fun getAll(): LiveData<List<HeldCart>>

    @Query("SELECT * FROM held_carts ORDER BY heldAt DESC")
    suspend fun getAllSync(): List<HeldCart>

    @Delete
    suspend fun delete(heldCart: HeldCart)

    @Query("DELETE FROM held_carts WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM held_carts")
    suspend fun deleteAll()
}
