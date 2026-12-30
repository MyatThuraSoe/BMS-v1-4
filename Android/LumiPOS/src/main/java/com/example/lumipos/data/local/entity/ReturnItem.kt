package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "return_items",
    foreignKeys = [
        ForeignKey(
            entity = Return::class,
            parentColumns = ["id"],
            childColumns = ["returnId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("returnId")]
)
data class ReturnItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val returnId: Long,
    val saleItemId: Long,
    val productId: Long,
    val productName: String,
    val sku: String = "",
    val quantity: Int,
    val unitPrice: Double,
    val totalPrice: Double,
    /** False when the item is damaged/unsellable and must not go back into stock. */
    val restocked: Boolean = true
)
