package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stock_movements")
data class StockMovement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val productName: String,
    val sku: String = "",
    val movementType: String,
    val quantity: Int,
    val referenceType: String = "",
    val referenceId: Long = 0,
    val createdByName: String = "",
    val description: String = "",
    val movementDate: Long = System.currentTimeMillis()
)
