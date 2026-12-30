package com.example.lumipos.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.entity.StockTransfer
import com.example.lumipos.data.local.entity.StockTransferItem

@Dao
interface StockTransferDao {
    @Query("SELECT * FROM stock_transfers ORDER BY createdAt DESC")
    fun getAll(): LiveData<List<StockTransfer>>

    @Query("SELECT * FROM stock_transfers WHERE id = :id")
    fun getByIdLive(id: Long): LiveData<StockTransfer?>

    @Query("SELECT * FROM stock_transfers WHERE id = :id")
    suspend fun getById(id: Long): StockTransfer?

    @Insert
    suspend fun insert(transfer: StockTransfer): Long

    @Update
    suspend fun update(transfer: StockTransfer)

    @Query("DELETE FROM stock_transfers WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface StockTransferItemDao {
    @Query("SELECT * FROM stock_transfer_items WHERE transferId = :transferId ORDER BY productName")
    fun getByTransferLive(transferId: Long): LiveData<List<StockTransferItem>>

    @Query("SELECT * FROM stock_transfer_items WHERE transferId = :transferId ORDER BY productName")
    suspend fun getByTransfer(transferId: Long): List<StockTransferItem>

    @Insert
    suspend fun insertAll(items: List<StockTransferItem>)

    @Query("DELETE FROM stock_transfer_items WHERE transferId = :transferId")
    suspend fun deleteByTransfer(transferId: Long)
}
