package com.example.lumipos.data.local.dao

import androidx.lifecycle.LiveData
import androidx.paging.PagingSource
import androidx.room.*
import com.example.lumipos.data.local.entity.Product

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getAllActive(): LiveData<List<Product>>

    @Query("SELECT * FROM products WHERE isActive = 1 ORDER BY createdAt DESC")
    suspend fun getAllActiveList(): List<Product>

    @Query("SELECT * FROM products ORDER BY createdAt DESC")
    fun getAll(): LiveData<List<Product>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getById(id: Long): Product?

    @Query("SELECT * FROM products WHERE id = :id")
    fun getByIdLive(id: Long): LiveData<Product?>

    /**
     * id -> costPrice for every product, archived ones included.
     *
     * Deliberately not `getAllActiveList()`: that is `SELECT *` and would drag every product's
     * imageBytes into memory just to read a cost. Used when stamping the cost basis onto a sale
     * line, which has to work even for a product archived since the order was taken.
     *
     * `@MapColumn` (type-use) rather than the older `@MapInfo`, which Room 2.6 deprecates.
     */
    @Query("SELECT id, costPrice FROM products")
    suspend fun getCostPriceMap(): Map<
        @MapColumn(columnName = "id") Long,
        @MapColumn(columnName = "costPrice") Double
        >

    @Query("SELECT * FROM products WHERE sku = :sku LIMIT 1")
    suspend fun getBySku(sku: String): Product?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: Product): Long

    @Update
    suspend fun update(product: Product)

    @Delete
    suspend fun delete(product: Product)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM products WHERE isActive = 1 AND (name LIKE '%' || :query || '%' OR sku LIKE '%' || :query || '%') ORDER BY name")
    fun search(query: String): LiveData<List<Product>>

    @Query("SELECT * FROM products WHERE isActive = 1 AND (name LIKE '%' || :query || '%' OR sku LIKE '%' || :query || '%') ORDER BY name")
    suspend fun searchList(query: String): List<Product>

    @Query("SELECT * FROM products WHERE isActive = 1 AND categoryId = :categoryId ORDER BY name")
    fun getByCategory(categoryId: Long): LiveData<List<Product>>

    @Query("SELECT * FROM products WHERE isActive = 1 AND categoryId = :categoryId ORDER BY name")
    suspend fun getByCategoryList(categoryId: Long): List<Product>

    @Query("SELECT * FROM products WHERE isActive = 1 AND (:categoryId IS NULL OR categoryId = :categoryId) ORDER BY createdAt DESC")
    fun getAllActivePaged(categoryId: Long?): PagingSource<Int, Product>

    @Query("SELECT * FROM products WHERE isActive = 1 AND (name LIKE '%' || :query || '%' OR sku LIKE '%' || :query || '%') AND (:categoryId IS NULL OR categoryId = :categoryId) ORDER BY name")
    fun searchActivePaged(query: String, categoryId: Long?): PagingSource<Int, Product>

    @Query("SELECT * FROM products WHERE isActive = 1 AND (:query = '' OR name LIKE '%' || :query || '%' OR sku LIKE '%' || :query || '%') AND (:categoryId IS NULL OR categoryId = :categoryId) ORDER BY name")
    fun getForPosPaged(query: String, categoryId: Long?): PagingSource<Int, Product>

    @Query("SELECT * FROM products WHERE isActive = 1 AND stockQuantity <= minStockLevel")
    fun getLowStock(): LiveData<List<Product>>

    @Query("SELECT * FROM products WHERE isActive = 1 AND stockQuantity <= minStockLevel")
    suspend fun getLowStockList(): List<Product>

    @Query("SELECT * FROM products WHERE isActive = 1 AND stockQuantity = 0")
    suspend fun getOutOfStock(): List<Product>

    @Query("SELECT * FROM products WHERE isActive = 1 AND expiryDate IS NOT NULL AND expiryDate <= :cutoff AND stockQuantity > 0 ORDER BY expiryDate")
    suspend fun getExpiringBy(cutoff: Long): List<Product>

    @Query("SELECT COUNT(*) FROM products WHERE isActive = 1 AND expiryDate IS NOT NULL AND expiryDate <= :cutoff AND stockQuantity > 0")
    fun getExpiringCountBy(cutoff: Long): LiveData<Int>

    @Query("SELECT COUNT(*) FROM products WHERE isActive = 1 AND expiryDate IS NOT NULL AND expiryDate < :now AND stockQuantity > 0")
    fun getExpiredCount(now: Long): LiveData<Int>

    @Query("SELECT COUNT(*) FROM products WHERE isActive = 1")
    fun getActiveCount(): LiveData<Int>

    @Query("SELECT SUM(stockQuantity * unitPrice) FROM products WHERE isActive = 1")
    fun getTotalInventoryValue(): LiveData<Double?>

    @Query("SELECT COUNT(*) FROM products WHERE isActive = 1 AND stockQuantity <= minStockLevel")
    fun getLowStockCount(): LiveData<Int>

    @Query("SELECT COUNT(*) FROM products WHERE isActive = 1 AND stockQuantity = 0")
    fun getOutOfStockCount(): LiveData<Int>

    @Query("UPDATE products SET stockQuantity = stockQuantity + :quantity WHERE id = :productId")
    suspend fun updateStock(productId: Long, quantity: Int)

    @Query("UPDATE products SET stockQuantity = :quantity WHERE id = :productId")
    suspend fun setStock(productId: Long, quantity: Int)

    @Query("SELECT * FROM products WHERE isActive = 1 AND stockQuantity > 0 ORDER BY name")
    suspend fun getInStock(): List<Product>

    @Query("""
        SELECT p.* FROM products p
        WHERE p.isActive = 1 AND p.stockQuantity > 0
        AND (p.name LIKE '%' || :query || '%' OR p.sku LIKE '%' || :query || '%')
        ORDER BY p.name
        LIMIT :limit
    """)
    suspend fun searchForPos(query: String, limit: Int = 100): List<Product>

    @Query("SELECT * FROM products WHERE isActive = 1 ORDER BY name")
    suspend fun getAllForPos(): List<Product>

    @Query("SELECT * FROM products WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Long>): List<Product>

    @Query("SELECT COUNT(*) FROM products")
    suspend fun getTotalCount(): Int

    @Query("SELECT SUM(stockQuantity) FROM products WHERE isActive = 1")
    fun getTotalUnits(): LiveData<Int?>
}
