package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ar_payments")
data class ArPayment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val saleId: Long,
    val invoiceNumber: String,
    val customerId: Long,
    val customerName: String = "",
    val amount: Double,
    val notes: String = "",
    val recordedByName: String = "",
    val paymentDate: Long = System.currentTimeMillis()
)
