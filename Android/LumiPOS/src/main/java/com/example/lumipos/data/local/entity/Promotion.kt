package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A pricing rule evaluated automatically against the cart at checkout.
 *
 * [type] is one of:
 *  - PERCENT   : [percentOff]% off each matching unit.
 *  - AMOUNT    : [amountOff] off each matching unit.
 *  - BOGO      : buy [buyQty], get [getQty] free (the cheapest qualifying units are free).
 *  - QUANTITY  : [bundleQty] for [bundlePrice] (e.g. 3 for 10).
 *
 * [scope] narrows which products qualify: ALL, PRODUCT ([productId]) or CATEGORY ([categoryId]).
 *
 * [startMinute]/[endMinute] are minutes past midnight and gate the promotion to a daily window
 * ("Happy Hour"). Use -1 for both to run all day. When start > end the window wraps midnight.
 */
@Entity(tableName = "promotions")
data class Promotion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String,
    val scope: String = "ALL",
    val productId: Long? = null,
    val categoryId: Long? = null,
    val percentOff: Double = 0.0,
    val amountOff: Double = 0.0,
    val buyQty: Int = 0,
    val getQty: Int = 0,
    val bundleQty: Int = 0,
    val bundlePrice: Double = 0.0,
    val startMinute: Int = -1,
    val endMinute: Int = -1,
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
