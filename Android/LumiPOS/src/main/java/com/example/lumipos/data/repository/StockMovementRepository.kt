package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.StockMovementDao
import com.example.lumipos.data.local.entity.StockMovement

class StockMovementRepository(private val stockMovementDao: StockMovementDao) {
    val allMovements: LiveData<List<StockMovement>> = stockMovementDao.getAll()

    fun getByProduct(productId: Long): LiveData<List<StockMovement>> = stockMovementDao.getByProduct(productId)
    fun getByType(type: String): LiveData<List<StockMovement>> = stockMovementDao.getByType(type)

    suspend fun getAllList(): List<StockMovement> = stockMovementDao.getAllList()
    suspend fun getByDateRange(startDate: Long, endDate: Long): List<StockMovement> = stockMovementDao.getByDateRange(startDate, endDate)
    suspend fun getInboundMovements(startDate: Long, endDate: Long): List<StockMovement> = stockMovementDao.getInboundMovements(startDate, endDate)
    suspend fun getOutboundMovements(startDate: Long, endDate: Long): List<StockMovement> = stockMovementDao.getOutboundMovements(startDate, endDate)
    suspend fun insert(movement: StockMovement): Long = stockMovementDao.insert(movement)
}
