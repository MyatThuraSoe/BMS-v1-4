package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * An internal transfer of stock between two named locations (branches, consignment, etc.).
 *
 * The app keeps a single stock pool per product, so a transfer is modelled as a workflow:
 * DRAFT (editable, no stock effect) -> SENT (stock deducted as it leaves) -> RECEIVED
 * (stock added back when it arrives at the destination). CANCELLED applies from DRAFT only.
 * Every state change writes a StockMovement so the trail is auditable.
 */
@Entity(tableName = "stock_transfers")
data class StockTransfer(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val transferNumber: String,
    val fromLocation: String,
    val toLocation: String,
    // DRAFT | SENT | RECEIVED | CANCELLED
    val status: String = "DRAFT",
    val notes: String = "",
    val createdBy: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val sentAt: Long? = null,
    val receivedAt: Long? = null
)
