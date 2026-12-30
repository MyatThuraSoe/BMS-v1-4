package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.PurchaseDao
import com.example.lumipos.data.local.dao.PurchaseItemDao
import com.example.lumipos.data.local.entity.Purchase
import com.example.lumipos.data.local.entity.PurchaseItem

class PurchaseRepository(
    private val purchaseDao: PurchaseDao,
    private val purchaseItemDao: PurchaseItemDao
) {
    val allPurchases: LiveData<List<Purchase>> = purchaseDao.getAll()

    fun getByIdLive(id: Long): LiveData<Purchase?> = purchaseDao.getByIdLive(id)

    suspend fun getAllList(): List<Purchase> = purchaseDao.getAllList()
    suspend fun getById(id: Long): Purchase? = purchaseDao.getById(id)
    suspend fun insert(purchase: Purchase): Long = purchaseDao.insert(purchase)
    suspend fun update(purchase: Purchase) = purchaseDao.update(purchase)
    suspend fun delete(purchase: Purchase) = purchaseDao.delete(purchase)
    suspend fun deleteById(id: Long) = purchaseDao.deleteById(id)
    suspend fun updatePaymentStatus(id: Long, status: String) = purchaseDao.updatePaymentStatus(id, status)

    suspend fun getItemsByPurchaseId(purchaseId: Long): List<PurchaseItem> = purchaseItemDao.getByPurchaseIdList(purchaseId)
    fun getItemsByPurchaseIdLive(purchaseId: Long): LiveData<List<PurchaseItem>> = purchaseItemDao.getByPurchaseId(purchaseId)
    suspend fun insertItems(items: List<PurchaseItem>) = purchaseItemDao.insertAll(items)
}
