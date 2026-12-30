package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One product line in a [StockTake]. [systemQuantity] is the snapshot taken when the count started;
 * [countedQuantity] is null until the counter enters a number.
 */
@Entity(
    tableName = "stock_take_items",
    indices = [Index("stockTakeId"), Index("productId")]
)
data class StockTakeItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val stockTakeId: Long,
    val productId: Long,
    val productName: String,
    val sku: String = "",
    val systemQuantity: Int = 0,
    val countedQuantity: Int? = null
) {
    val variance: Int? get() = countedQuantity?.let { it - systemQuantity }
}
