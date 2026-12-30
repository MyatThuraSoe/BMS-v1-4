package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shifts")
data class Shift(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cashierId: Long = 0,
    val cashierName: String = "",
    val openingTime: Long = System.currentTimeMillis(),
    val closingTime: Long? = null,
    val openingAmount: Double = 0.0,
    val closingAmount: Double? = null,
    val expectedAmount: Double? = null,
    val variance: Double? = null,
    val cashSalesTotal: Double = 0.0,
    val status: String = "OPEN",
    val notes: String = ""
)
