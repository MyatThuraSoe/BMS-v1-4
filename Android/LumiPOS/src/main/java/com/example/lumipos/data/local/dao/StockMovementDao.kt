package com.example.lumipos.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.lumipos.data.local.entity.StockMovement

@Dao
interface StockMovementDao {
    @Query("SELECT * FROM stock_movements ORDER BY movementDate DESC")
    fun getAll(): LiveData<List<StockMovement>>

    @Query("SELECT * FROM stock_movements ORDER BY movementDate DESC")
    suspend fun getAllList(): List<StockMovement>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(movement: StockMovement): Long

    @Query("SELECT * FROM stock_movements WHERE productId = :productId ORDER BY movementDate DESC")
    fun getByProduct(productId: Long): LiveData<List<StockMovement>>

    @Query("SELECT * FROM stock_movements WHERE movementDate BETWEEN :startDate AND :endDate ORDER BY movementDate DESC")
    suspend fun getByDateRange(startDate: Long, endDate: Long): List<StockMovement>

    @Query("SELECT * FROM stock_movements WHERE movementType = :type ORDER BY movementDate DESC")
    fun getByType(type: String): LiveData<List<StockMovement>>

    @Query("SELECT * FROM stock_movements WHERE movementDate BETWEEN :startDate AND :endDate AND movementType IN ('IN', 'ADJUSTMENT_IN') ORDER BY movementDate DESC")
    suspend fun getInboundMovements(startDate: Long, endDate: Long): List<StockMovement>

    @Query("SELECT * FROM stock_movements WHERE movementDate BETWEEN :startDate AND :endDate AND movementType IN ('OUT', 'ADJUSTMENT_OUT') ORDER BY movementDate DESC")
    suspend fun getOutboundMovements(startDate: Long, endDate: Long): List<StockMovement>
}
