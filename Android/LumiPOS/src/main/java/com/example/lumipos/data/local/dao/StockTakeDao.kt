package com.example.lumipos.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.entity.StockTake
import com.example.lumipos.data.local.entity.StockTakeItem

@Dao
interface StockTakeDao {
    @Query("SELECT * FROM stock_takes ORDER BY startedAt DESC")
    fun getAll(): LiveData<List<StockTake>>

    @Query("SELECT * FROM stock_takes WHERE id = :id")
    fun getByIdLive(id: Long): LiveData<StockTake?>

    @Query("SELECT * FROM stock_takes WHERE id = :id")
    suspend fun getById(id: Long): StockTake?

    @Insert
    suspend fun insert(stockTake: StockTake): Long

    @Update
    suspend fun update(stockTake: StockTake)

    @Query("DELETE FROM stock_takes WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface StockTakeItemDao {
    @Query("SELECT * FROM stock_take_items WHERE stockTakeId = :stockTakeId ORDER BY productName")
    fun getByTakeLive(stockTakeId: Long): LiveData<List<StockTakeItem>>

    @Query("SELECT * FROM stock_take_items WHERE stockTakeId = :stockTakeId ORDER BY productName")
    suspend fun getByTake(stockTakeId: Long): List<StockTakeItem>

    @Insert
    suspend fun insertAll(items: List<StockTakeItem>)

    @Query("UPDATE stock_take_items SET countedQuantity = :counted WHERE id = :itemId")
    suspend fun setCounted(itemId: Long, counted: Int?)

    @Query("UPDATE stock_take_items SET countedQuantity = :counted WHERE stockTakeId = :stockTakeId AND productId = :productId")
    suspend fun setCountedByProduct(stockTakeId: Long, productId: Long, counted: Int?)

    @Query("DELETE FROM stock_take_items WHERE stockTakeId = :stockTakeId")
    suspend fun deleteByTake(stockTakeId: Long)
}
