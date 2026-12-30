package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.ProductDao
import com.example.lumipos.data.local.dao.StockMovementDao
import com.example.lumipos.data.local.dao.StockTransferDao
import com.example.lumipos.data.local.dao.StockTransferItemDao
import com.example.lumipos.data.local.entity.StockMovement
import com.example.lumipos.data.local.entity.StockTransfer
import com.example.lumipos.data.local.entity.StockTransferItem
import com.example.lumipos.util.DateFormatter

class StockTransferRepository(
    private val transferDao: StockTransferDao,
    private val transferItemDao: StockTransferItemDao,
    private val productDao: ProductDao,
    private val stockMovementDao: StockMovementDao
) {
    val allTransfers: LiveData<List<StockTransfer>> = transferDao.getAll()
    fun getByIdLive(id: Long): LiveData<StockTransfer?> = transferDao.getByIdLive(id)
    suspend fun getById(id: Long): StockTransfer? = transferDao.getById(id)
    fun getItemsLive(id: Long): LiveData<List<StockTransferItem>> = transferItemDao.getByTransferLive(id)

    suspend fun createDraft(
        fromLocation: String,
        toLocation: String,
        notes: String,
        createdBy: String,
        items: List<StockTransferItem>
    ): Long {
        val id = transferDao.insert(
            StockTransfer(
                transferNumber = DateFormatter.generateTransferNumber(),
                fromLocation = fromLocation,
                toLocation = toLocation,
                notes = notes,
                createdBy = createdBy,
                status = "DRAFT"
            )
        )
        if (items.isNotEmpty()) {
            transferItemDao.insertAll(items.map { it.copy(id = 0, transferId = id) })
        }
        return id
    }

    /** Deducts the transferred quantity from stock and marks the transfer SENT. */
    suspend fun sendTransfer(id: Long, byUser: String) {
        val transfer = transferDao.getById(id) ?: return
        if (transfer.status != "DRAFT") return
        val items = transferItemDao.getByTransfer(id)
        for (item in items) {
            productDao.updateStock(item.productId, -item.quantity)
            stockMovementDao.insert(
                StockMovement(
                    productId = item.productId,
                    productName = item.productName,
                    sku = item.sku,
                    movementType = "TRANSFER_OUT",
                    quantity = item.quantity,
                    referenceType = "STOCK_TRANSFER",
                    referenceId = id,
                    createdByName = byUser,
                    description = "Transfer ${transfer.transferNumber} to ${transfer.toLocation}"
                )
            )
        }
        transferDao.update(transfer.copy(status = "SENT", sentAt = System.currentTimeMillis()))
    }

    /** Adds the transferred quantity back to stock when a sent transfer arrives. */
    suspend fun receiveTransfer(id: Long, byUser: String) {
        val transfer = transferDao.getById(id) ?: return
        if (transfer.status != "SENT") return
        val items = transferItemDao.getByTransfer(id)
        for (item in items) {
            productDao.updateStock(item.productId, item.quantity)
            stockMovementDao.insert(
                StockMovement(
                    productId = item.productId,
                    productName = item.productName,
                    sku = item.sku,
                    movementType = "TRANSFER_IN",
                    quantity = item.quantity,
                    referenceType = "STOCK_TRANSFER",
                    referenceId = id,
                    createdByName = byUser,
                    description = "Transfer ${transfer.transferNumber} received from ${transfer.fromLocation}"
                )
            )
        }
        transferDao.update(transfer.copy(status = "RECEIVED", receivedAt = System.currentTimeMillis()))
    }

    suspend fun cancelTransfer(id: Long) {
        val transfer = transferDao.getById(id) ?: return
        if (transfer.status == "DRAFT") {
            transferDao.update(transfer.copy(status = "CANCELLED"))
        }
    }

    suspend fun deleteTransfer(id: Long) {
        transferItemDao.deleteByTransfer(id)
        transferDao.deleteById(id)
    }
}
