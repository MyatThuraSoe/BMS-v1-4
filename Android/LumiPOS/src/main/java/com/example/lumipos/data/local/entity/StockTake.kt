package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A physical stock-count session ("blind count").
 *
 * While IN_PROGRESS each [StockTakeItem] keeps the counted quantity and hides the system quantity
 * from the counter. Completing the count applies the counted quantities to stock and logs the
 * variance as an adjustment.
 */
@Entity(tableName = "stock_takes")
data class StockTake(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val countNumber: String,
    // IN_PROGRESS | COMPLETED | CANCELLED
    val status: String = "IN_PROGRESS",
    val notes: String = "",
    val startedBy: String = "",
    val startedAt: Long = System.currentTimeMillis(),
    val completedBy: String = "",
    val completedAt: Long? = null
)
