package com.example.lumipos.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.lumipos.data.local.entity.ArPayment

@Dao
interface ArPaymentDao {
    @Query("SELECT * FROM ar_payments ORDER BY paymentDate DESC")
    fun getAll(): LiveData<List<ArPayment>>

    @Query("SELECT * FROM ar_payments WHERE saleId = :saleId ORDER BY paymentDate DESC")
    fun getBySaleId(saleId: Long): LiveData<List<ArPayment>>

    @Query("SELECT * FROM ar_payments WHERE saleId = :saleId ORDER BY paymentDate DESC")
    suspend fun getBySaleIdList(saleId: Long): List<ArPayment>

    @Query("SELECT * FROM ar_payments WHERE customerId = :customerId ORDER BY paymentDate DESC")
    fun getByCustomerId(customerId: Long): LiveData<List<ArPayment>>

    @Query("SELECT * FROM ar_payments WHERE customerId = :customerId ORDER BY paymentDate DESC")
    suspend fun getByCustomerIdList(customerId: Long): List<ArPayment>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payment: ArPayment): Long

    @Delete
    suspend fun delete(payment: ArPayment)

    @Query("SELECT SUM(amount) FROM ar_payments WHERE saleId = :saleId")
    suspend fun getTotalPaidForSale(saleId: Long): Double?
}
