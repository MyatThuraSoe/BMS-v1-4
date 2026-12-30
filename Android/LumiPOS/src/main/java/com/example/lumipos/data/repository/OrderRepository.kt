package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.OrderDao
import com.example.lumipos.data.local.dao.OrderItemDao
import com.example.lumipos.data.local.entity.Order
import com.example.lumipos.data.local.entity.OrderItem

class OrderRepository(
    private val orderDao: OrderDao,
    private val orderItemDao: OrderItemDao
) {
    val allOrders: LiveData<List<Order>> = orderDao.getAll()
    val pendingCount: LiveData<Int> = orderDao.getPendingCount()

    fun getByStatus(status: String): LiveData<List<Order>> = orderDao.getByStatus(status)
    fun getByIdLive(id: Long): LiveData<Order?> = orderDao.getByIdLive(id)

    suspend fun getAllList(): List<Order> = orderDao.getAllList()
    suspend fun getById(id: Long): Order? = orderDao.getById(id)
    suspend fun getByStatusList(status: String): List<Order> = orderDao.getByStatusList(status)
    suspend fun insert(order: Order): Long = orderDao.insert(order)
    suspend fun update(order: Order) = orderDao.update(order)
    suspend fun cancel(id: Long, reason: String) = orderDao.cancel(id, System.currentTimeMillis(), reason)
    suspend fun convert(id: Long) = orderDao.updateStatus(id, "CONVERTED", System.currentTimeMillis())

    suspend fun getItemsByOrderId(orderId: Long): List<OrderItem> = orderItemDao.getByOrderIdList(orderId)
    fun getItemsByOrderIdLive(orderId: Long): LiveData<List<OrderItem>> = orderItemDao.getByOrderId(orderId)
    suspend fun insertItems(items: List<OrderItem>) = orderItemDao.insertAll(items)
}
