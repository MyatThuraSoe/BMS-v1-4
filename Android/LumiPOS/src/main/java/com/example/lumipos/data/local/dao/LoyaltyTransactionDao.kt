package com.example.lumipos.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.lumipos.data.local.entity.LoyaltyTransaction

@Dao
interface LoyaltyTransactionDao {
    @Query("SELECT * FROM loyalty_transactions WHERE customerId = :customerId ORDER BY createdAt DESC")
    fun getByCustomer(customerId: Long): LiveData<List<LoyaltyTransaction>>

    @Query("SELECT * FROM loyalty_transactions WHERE customerId = :customerId ORDER BY createdAt DESC")
    suspend fun getByCustomerList(customerId: Long): List<LoyaltyTransaction>

    @Insert
    suspend fun insert(transaction: LoyaltyTransaction): Long
}
