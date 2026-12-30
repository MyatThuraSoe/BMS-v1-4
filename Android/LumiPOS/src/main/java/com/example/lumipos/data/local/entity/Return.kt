package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A customer return against a prior sale.
 *
 * Partial returns are supported: each line can be returned in full or in part, and the
 * already-returned quantity is tracked on [SaleItem.quantityRefunded] so the same units can
 * never be refunded twice.
 */
@Entity(
    tableName = "returns",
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
data class Return(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val returnNumber: String,
    val saleId: Long,
    val invoiceNumber: String,
    val customerId: Long? = null,
    val customerName: String = "Walk-in",
    val reason: String = "",
    /** CASH, CARD, STORE_CREDIT or OFFSET (credited against an outstanding balance). */
    val refundMethod: String = "CASH",
    val totalRefund: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis(),
    val shiftId: Long? = null
)
