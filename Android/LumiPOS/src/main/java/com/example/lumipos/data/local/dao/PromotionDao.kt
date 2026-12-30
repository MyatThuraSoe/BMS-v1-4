package com.example.lumipos.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.lumipos.data.local.entity.Promotion

@Dao
interface PromotionDao {
    @Query("SELECT * FROM promotions ORDER BY createdAt DESC")
    fun getAll(): LiveData<List<Promotion>>

    @Query("SELECT * FROM promotions WHERE active = 1 ORDER BY createdAt DESC")
    suspend fun getActive(): List<Promotion>

    @Query("SELECT * FROM promotions ORDER BY createdAt DESC")
    suspend fun getAllList(): List<Promotion>

    @Query("SELECT * FROM promotions WHERE id = :id")
    suspend fun getById(id: Long): Promotion?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(promotion: Promotion): Long

    @Update
    suspend fun update(promotion: Promotion)

    @Delete
    suspend fun delete(promotion: Promotion)
}
