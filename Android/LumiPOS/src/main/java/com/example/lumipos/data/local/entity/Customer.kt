package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val firstName: String,
    val lastName: String,
    val phone: String = "",
    val phones: String = "",
    val email: String = "",
    val address: String = "",
    val city: String = "",
    val creditLimit: Double? = null,
    val currentBalance: Double = 0.0,
    val loyaltyPoints: Int = 0,
    val storeCredit: Double = 0.0,
    /** B2B price group: RETAIL, WHOLESALE or VIP. Drives which product price is used at the POS. */
    val tier: String = TIER_RETAIL,
    val isQuickAdd: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val fullName: String get() = "$firstName $lastName".trim()

    companion object {
        const val TIER_RETAIL = "RETAIL"
        const val TIER_WHOLESALE = "WHOLESALE"
        const val TIER_VIP = "VIP"
        val TIERS = listOf(TIER_RETAIL, TIER_WHOLESALE, TIER_VIP)
    }
}
