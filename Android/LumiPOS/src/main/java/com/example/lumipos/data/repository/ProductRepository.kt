package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.ProductDao
import com.example.lumipos.data.local.entity.Product

class ProductRepository(private val productDao: ProductDao) {
    val allActiveProducts: LiveData<List<Product>> = productDao.getAllActive()
    val allProducts: LiveData<List<Product>> = productDao.getAll()
    val lowStockProducts: LiveData<List<Product>> = productDao.getLowStock()
    val activeCount: LiveData<Int> = productDao.getActiveCount()
    val totalInventoryValue: LiveData<Double?> = productDao.getTotalInventoryValue()
    val lowStockCount: LiveData<Int> = productDao.getLowStockCount()
    val outOfStockCount: LiveData<Int> = productDao.getOutOfStockCount()
    val totalUnits: LiveData<Int?> = productDao.getTotalUnits()

    fun search(query: String): LiveData<List<Product>> = productDao.search(query)
    fun getByCategory(categoryId: Long): LiveData<List<Product>> = productDao.getByCategory(categoryId)
    fun getByIdLive(id: Long): LiveData<Product?> = productDao.getByIdLive(id)

    suspend fun getAllActiveList(): List<Product> = productDao.getAllActiveList()
    suspend fun getAllActiveForPos(): List<Product> = productDao.getAllForPos()
    suspend fun getById(id: Long): Product? = productDao.getById(id)

    suspend fun getByIdList(ids: List<Long>): List<Product> = if (ids.isEmpty()) emptyList() else productDao.getByIds(ids)

    /** id -> costPrice for every product; used to stamp the cost basis onto a sale line. */
    suspend fun getCostPriceMap(): Map<Long, Double> = productDao.getCostPriceMap()
    suspend fun getBySku(sku: String): Product? = productDao.getBySku(sku)
    suspend fun searchList(query: String): List<Product> = productDao.searchList(query)
    suspend fun searchForPos(query: String, limit: Int = 100): List<Product> = productDao.searchForPos(query, limit)
    suspend fun getByCategoryList(categoryId: Long): List<Product> = productDao.getByCategoryList(categoryId)
    suspend fun getExpiringBy(cutoff: Long): List<Product> = productDao.getExpiringBy(cutoff)
    fun getExpiringCountBy(cutoff: Long): LiveData<Int> = productDao.getExpiringCountBy(cutoff)
    fun getExpiredCount(now: Long): LiveData<Int> = productDao.getExpiredCount(now)
    suspend fun getLowStockList(): List<Product> = productDao.getLowStockList()
    suspend fun getOutOfStock(): List<Product> = productDao.getOutOfStock()
    suspend fun getInStock(): List<Product> = productDao.getInStock()
    suspend fun insert(product: Product): Long = productDao.insert(product)
    suspend fun update(product: Product) = productDao.update(product)
    suspend fun delete(product: Product) = productDao.delete(product)
    suspend fun deleteById(id: Long) = productDao.deleteById(id)
    suspend fun updateStock(productId: Long, quantity: Int) = productDao.updateStock(productId, quantity)
    suspend fun setStock(productId: Long, quantity: Int) = productDao.setStock(productId, quantity)
    suspend fun getTotalCount(): Int = productDao.getTotalCount()
}
