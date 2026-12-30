package com.example.lumipos.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.lumipos.data.local.entity.Purchase
import com.example.lumipos.data.local.entity.PurchaseItem

@Dao
interface PurchaseDao {
    @Query("SELECT * FROM purchases ORDER BY purchaseDate DESC")
    fun getAll(): LiveData<List<Purchase>>

    @Query("SELECT * FROM purchases ORDER BY purchaseDate DESC")
    suspend fun getAllList(): List<Purchase>

    @Query("SELECT * FROM purchases WHERE id = :id")
    suspend fun getById(id: Long): Purchase?

    @Query("SELECT * FROM purchases WHERE id = :id")
    fun getByIdLive(id: Long): LiveData<Purchase?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(purchase: Purchase): Long

    @Update
    suspend fun update(purchase: Purchase)

    @Delete
    suspend fun delete(purchase: Purchase)

    @Query("DELETE FROM purchases WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE purchases SET paymentStatus = :status WHERE id = :id")
    suspend fun updatePaymentStatus(id: Long, status: String)

    /** Input tax paid on purchases in a period; feeds the tax liability report. */
    @Query("SELECT SUM(taxAmount) FROM purchases WHERE purchaseDate BETWEEN :startDate AND :endDate")
    suspend fun getTaxPaid(startDate: Long, endDate: Long): Double?
}

@Dao
interface PurchaseItemDao {
    @Query("SELECT * FROM purchase_items WHERE purchaseId = :purchaseId")
    fun getByPurchaseId(purchaseId: Long): LiveData<List<PurchaseItem>>

    @Query("SELECT * FROM purchase_items WHERE purchaseId = :purchaseId")
    suspend fun getByPurchaseIdList(purchaseId: Long): List<PurchaseItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PurchaseItem>)
}
