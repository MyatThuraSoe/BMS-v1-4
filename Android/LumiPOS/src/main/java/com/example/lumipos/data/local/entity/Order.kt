package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderNumber: String,
    val customerId: Long? = null,
    val customerName: String = "Walk-in",
    val cashierName: String = "",
    val cashierId: Long = 0,
    val status: String = "PENDING",
    val itemCount: Int = 0,
    val totalAmount: Double = 0.0,
    val subtotal: Double = 0.0,
    val taxAmount: Double = 0.0,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val convertedAt: Long? = null,
    val cancelledAt: Long? = null,
    val cancelReason: String? = null
)
