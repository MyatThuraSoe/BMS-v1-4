package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Audit trail for a customer's loyalty points and store-credit wallet.
 *
 * [pointsDelta] and [creditDelta] are signed: positive = earned / credited, negative = redeemed /
 * spent. [balancePoints] / [balanceCredit] snapshot the balance after the change for quick display.
 */
@Entity(
    tableName = "loyalty_transactions",
    indices = [Index("customerId")]
)
data class LoyaltyTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    // EARN | REDEEM | CREDIT_ADD | CREDIT_USE | ADJUST
    val type: String,
    val pointsDelta: Int = 0,
    val creditDelta: Double = 0.0,
    val balancePoints: Int = 0,
    val balanceCredit: Double = 0.0,
    val referenceType: String = "",
    val referenceId: Long = 0,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
