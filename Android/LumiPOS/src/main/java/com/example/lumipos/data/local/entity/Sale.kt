package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.lumipos.data.local.StringListConverter

@Entity(tableName = "sales")
@TypeConverters(StringListConverter::class)
data class Sale(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,
    val customerId: Long? = null,
    val customerName: String = "Walk-in",
    val cashierName: String = "",
    val cashierId: Long = 0,
    val saleType: String = "CASH",
    val paymentMethod: String = "CASH",
    val paymentStatus: String = "PAID",
    val saleDate: Long = System.currentTimeMillis(),
    val dueDate: Long? = null,
    val subtotal: Double = 0.0,
    val taxAmount: Double = 0.0,
    val discountAmount: Double = 0.0,
    val discountType: String = "NONE",
    val totalAmount: Double = 0.0,
    val amountPaid: Double = 0.0,
    val amountRefunded: Double = 0.0,
    val isVoided: Boolean = false,
    val voidReason: String? = null,
    val voidedAt: Long? = null,
    val notes: String = "",
    val shiftId: Long? = null
)
