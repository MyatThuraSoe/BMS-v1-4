package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.ProductDao
import com.example.lumipos.data.local.dao.StockMovementDao
import com.example.lumipos.data.local.dao.StockTakeDao
import com.example.lumipos.data.local.dao.StockTakeItemDao
import com.example.lumipos.data.local.entity.StockMovement
import com.example.lumipos.data.local.entity.StockTake
import com.example.lumipos.data.local.entity.StockTakeItem
import com.example.lumipos.util.DateFormatter
import kotlin.math.abs

class StockTakeRepository(
    private val stockTakeDao: StockTakeDao,
    private val stockTakeItemDao: StockTakeItemDao,
    private val productDao: ProductDao,
    private val stockMovementDao: StockMovementDao
) {
    val allTakes: LiveData<List<StockTake>> = stockTakeDao.getAll()

    fun getByIdLive(id: Long): LiveData<StockTake?> = stockTakeDao.getByIdLive(id)
    suspend fun getById(id: Long): StockTake? = stockTakeDao.getById(id)
    fun getItemsLive(takeId: Long): LiveData<List<StockTakeItem>> = stockTakeItemDao.getByTakeLive(takeId)

    /** Starts a new blind count, snapshotting the system quantity of every active product. */
    suspend fun startCount(startedBy: String, notes: String = ""): Long {
        val takeId = stockTakeDao.insert(
            StockTake(
                countNumber = DateFormatter.generateCountNumber(),
                status = "IN_PROGRESS",
                notes = notes,
                startedBy = startedBy
            )
        )
        val items = productDao.getAllActiveList().map { product ->
            StockTakeItem(
                stockTakeId = takeId,
                productId = product.id,
                productName = product.name,
                sku = product.sku,
                systemQuantity = product.stockQuantity
            )
        }
        if (items.isNotEmpty()) stockTakeItemDao.insertAll(items)
        return takeId
    }

    suspend fun setCounted(itemId: Long, counted: Int?) = stockTakeItemDao.setCounted(itemId, counted)

    suspend fun removeTake(takeId: Long) {
        stockTakeItemDao.deleteByTake(takeId)
        stockTakeDao.deleteById(takeId)
    }

    /**
     * Completes a count: every entered quantity becomes the new stock on hand and each non-zero
     * variance is logged as an adjustment movement.
     */
    suspend fun completeCount(takeId: Long, completedBy: String) {
        val items = stockTakeItemDao.getByTake(takeId)
        for (item in items) {
            val counted = item.countedQuantity ?: continue
            val variance = counted - item.systemQuantity
            productDao.setStock(item.productId, counted)
            if (variance != 0) {
                stockMovementDao.insert(
                    StockMovement(
                        productId = item.productId,
                        productName = item.productName,
                        sku = item.sku,
                        movementType = if (variance > 0) "ADJUSTMENT_IN" else "ADJUSTMENT_OUT",
                        quantity = abs(variance),
                        referenceType = "STOCK_TAKE",
                        referenceId = takeId,
                        createdByName = completedBy,
                        description = "Stock take variance ${if (variance > 0) "+" else "-"}${abs(variance)}"
                    )
                )
            }
        }
        val take = stockTakeDao.getById(takeId) ?: return
        stockTakeDao.update(
            take.copy(
                status = "COMPLETED",
                completedBy = completedBy,
                completedAt = System.currentTimeMillis()
            )
        )
    }
}
