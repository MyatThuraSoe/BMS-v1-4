package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val description: String,
    val amount: Double,
    /** Input tax/VAT paid on this expense; feeds the tax liability report. */
    val taxAmount: Double = 0.0,
    val category: String = "",
    val receiptImageBytes: ByteArray? = null,
    val expenseDate: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Expense) return false
        return id == other.id && description == other.description && amount == other.amount
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + description.hashCode()
        result = 31 * result + amount.hashCode()
        return result
    }
}
