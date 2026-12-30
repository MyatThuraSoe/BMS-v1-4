package com.example.lumipos.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.lumipos.data.local.entity.Order
import com.example.lumipos.data.local.entity.OrderItem

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun getAll(): LiveData<List<Order>>

    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    suspend fun getAllList(): List<Order>

    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun getById(id: Long): Order?

    @Query("SELECT * FROM orders WHERE id = :id")
    fun getByIdLive(id: Long): LiveData<Order?>

    @Query("SELECT * FROM orders WHERE status = :status ORDER BY createdAt DESC")
    fun getByStatus(status: String): LiveData<List<Order>>

    @Query("SELECT * FROM orders WHERE status = :status ORDER BY createdAt DESC")
    suspend fun getByStatusList(status: String): List<Order>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(order: Order): Long

    @Update
    suspend fun update(order: Order)

    @Delete
    suspend fun delete(order: Order)

    @Query("UPDATE orders SET status = :status, convertedAt = :convertedAt WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, convertedAt: Long? = null)

    @Query("UPDATE orders SET status = 'CANCELLED', cancelledAt = :cancelledAt, cancelReason = :reason WHERE id = :id")
    suspend fun cancel(id: Long, cancelledAt: Long, reason: String)

    @Query("SELECT COUNT(*) FROM orders WHERE status = 'PENDING'")
    fun getPendingCount(): LiveData<Int>
}

@Dao
interface OrderItemDao {
    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    fun getByOrderId(orderId: Long): LiveData<List<OrderItem>>

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    suspend fun getByOrderIdList(orderId: Long): List<OrderItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<OrderItem>)

    @Delete
    suspend fun delete(item: OrderItem)
}
