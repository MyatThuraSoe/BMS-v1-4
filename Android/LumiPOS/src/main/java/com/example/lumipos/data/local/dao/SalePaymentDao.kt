package com.example.lumipos.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.lumipos.data.local.entity.SalePayment

@Dao
interface SalePaymentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(payments: List<SalePayment>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payment: SalePayment): Long

    @Query("SELECT * FROM sale_payments WHERE saleId = :saleId")
    suspend fun getBySaleId(saleId: Long): List<SalePayment>

    @Query("SELECT method, SUM(amount) as total FROM sale_payments GROUP BY method")
    suspend fun getTotalsByMethod(): List<MethodTotal>

    @Query("DELETE FROM sale_payments WHERE saleId = :saleId")
    suspend fun deleteBySaleId(saleId: Long)
}

data class MethodTotal(
    val method: String,
    val total: Double
)
