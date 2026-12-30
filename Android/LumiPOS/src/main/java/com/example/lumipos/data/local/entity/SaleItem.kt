package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sale_items",
    foreignKeys = [
        ForeignKey(
            entity = Sale::class,
            parentColumns = ["id"],
            childColumns = ["saleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("saleId")]
)
data class SaleItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val saleId: Long,
    val productId: Long,
    val productName: String,
    val sku: String = "",
    val quantity: Int,
    val unitPrice: Double,
    val costPrice: Double = 0.0,
    val taxAmount: Double = 0.0,
    val totalPrice: Double,
    val discountAmount: Double = 0.0,
    val quantityRefunded: Int = 0
)
