package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A single component of a split-tender payment.
 *
 * A sale can be paid with several methods at once (e.g. 50 cash + 50 card + 20 store credit).
 * Each applied payment is recorded as its own row so the drawer report and reconciliation can
 * break revenue down by method instead of only seeing the lump `Sale.amountPaid`.
 *
 * `saleId` is indexed because the AR and reports screens join on it.
 */
@Entity(
    tableName = "sale_payments",
    foreignKeys = [
        ForeignKey(
            entity = Sale::class,
            parentColumns = ["id"],
            childColumns = ["saleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["saleId"])]
)
data class SalePayment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val saleId: Long,
    /** CASH, CARD, STORE_CREDIT, etc. */
    val method: String,
    val amount: Double,
    val createdAt: Long = System.currentTimeMillis()
)
