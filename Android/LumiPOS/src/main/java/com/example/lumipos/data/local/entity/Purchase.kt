package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "purchases")
data class Purchase(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val purchaseNumber: String,
    val supplierId: Long = 0,
    val supplierName: String = "",
    val totalAmount: Double = 0.0,
    /** Input tax/VAT paid on this purchase; feeds the tax liability report. */
    val taxAmount: Double = 0.0,
    val paymentStatus: String = "PENDING",
    val purchaseDate: Long = System.currentTimeMillis(),
    val notes: String = ""
)
