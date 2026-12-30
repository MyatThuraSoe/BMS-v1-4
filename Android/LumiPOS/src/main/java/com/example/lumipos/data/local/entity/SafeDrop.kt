package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Cash skimmed out of the drawer mid-shift and moved to a safe. Recorded against the open shift so
 * the expected drawer figure and the close-out variance stay accurate.
 */
@Entity(tableName = "safe_drops")
data class SafeDrop(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val shiftId: Long,
    val amount: Double,
    val reason: String = "",
    val createdByName: String = "Cashier",
    val createdAt: Long = System.currentTimeMillis()
)
