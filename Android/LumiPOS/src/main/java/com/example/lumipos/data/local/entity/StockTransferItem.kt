package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stock_transfer_items",
    indices = [Index("transferId"), Index("productId")]
)
data class StockTransferItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val transferId: Long,
    val productId: Long,
    val productName: String,
    val sku: String = "",
    val quantity: Int = 1
)
