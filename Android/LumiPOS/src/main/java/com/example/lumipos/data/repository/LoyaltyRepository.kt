package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.CustomerDao
import com.example.lumipos.data.local.dao.LoyaltyTransactionDao
import com.example.lumipos.data.local.dao.SettingDao
import com.example.lumipos.data.local.entity.LoyaltyTransaction
import kotlin.math.floor

/**
 * Loyalty points and store-credit wallet.
 *
 * Earning is points-per-currency-unit spent; redemption converts points back to store credit at a
 * configurable rate. Both rates live in the `settings` key/value table so the shop can change them
 * without a schema change, and every movement is written to `loyalty_transactions` as an audit
 * trail with a post-change balance snapshot.
 */
class LoyaltyRepository(
    private val customerDao: CustomerDao,
    private val transactionDao: LoyaltyTransactionDao,
    private val settingDao: SettingDao
) {
    companion object {
        const val KEY_ENABLED = "loyalty_enabled"
        const val KEY_POINTS_PER_UNIT = "loyalty_points_per_unit"
        const val KEY_REDEEM_VALUE = "loyalty_redeem_value"
        const val DEFAULT_POINTS_PER_UNIT = 1.0
        const val DEFAULT_REDEEM_VALUE = 1.0
    }

    fun getTransactions(customerId: Long): LiveData<List<LoyaltyTransaction>> =
        transactionDao.getByCustomer(customerId)

    suspend fun isEnabled(): Boolean =
        settingDao.getValue(KEY_ENABLED)?.toBoolean() ?: true

    suspend fun pointsPerUnit(): Double =
        settingDao.getValue(KEY_POINTS_PER_UNIT)?.toDoubleOrNull() ?: DEFAULT_POINTS_PER_UNIT

    suspend fun redeemValue(): Double =
        settingDao.getValue(KEY_REDEEM_VALUE)?.toDoubleOrNull() ?: DEFAULT_REDEEM_VALUE

    suspend fun setEnabled(enabled: Boolean) =
        settingDao.insert(com.example.lumipos.data.local.entity.Setting(KEY_ENABLED, enabled.toString()))

    suspend fun setPointsPerUnit(value: Double) =
        settingDao.insert(com.example.lumipos.data.local.entity.Setting(KEY_POINTS_PER_UNIT, value.toString()))

    suspend fun setRedeemValue(value: Double) =
        settingDao.insert(com.example.lumipos.data.local.entity.Setting(KEY_REDEEM_VALUE, value.toString()))

    /** Awards points for a completed sale. Returns the number of points earned. */
    suspend fun earnPoints(customerId: Long, saleId: Long, amount: Double): Int {
        if (customerId <= 0 || amount <= 0.0) return 0
        if (!isEnabled()) return 0
        val points = floor(amount * pointsPerUnit()).toInt()
        if (points <= 0) return 0
        customerDao.addLoyaltyPoints(customerId, points)
        val customer = customerDao.getById(customerId)
        transactionDao.insert(
            LoyaltyTransaction(
                customerId = customerId,
                type = "EARN",
                pointsDelta = points,
                balancePoints = customer?.loyaltyPoints ?: 0,
                balanceCredit = customer?.storeCredit ?: 0.0,
                referenceType = "SALE",
                referenceId = saleId,
                description = "Earned $points points"
            )
        )
        return points
    }

    /**
     * Spends store credit against a sale, capped at both the requested [amount] and the customer's
     * available credit. Returns the credit actually applied.
     */
    suspend fun useStoreCredit(customerId: Long, saleId: Long, amount: Double): Double {
        if (customerId <= 0 || amount <= 0.0) return 0.0
        val customer = customerDao.getById(customerId) ?: return 0.0
        val applied = minOf(amount, customer.storeCredit)
        if (applied <= 0.0) return 0.0
        customerDao.addStoreCredit(customerId, -applied)
        val updated = customerDao.getById(customerId)
        transactionDao.insert(
            LoyaltyTransaction(
                customerId = customerId,
                type = "CREDIT_USE",
                creditDelta = -applied,
                balancePoints = updated?.loyaltyPoints ?: 0,
                balanceCredit = updated?.storeCredit ?: 0.0,
                referenceType = "SALE",
                referenceId = saleId,
                description = "Store credit used"
            )
        )
        return applied
    }

    /** Tops up a customer's wallet (e.g. a refund issued as credit, or a manual top-up). */
    suspend fun addStoreCredit(customerId: Long, amount: Double, description: String = "Store credit added") {
        if (customerId <= 0 || amount == 0.0) return
        customerDao.addStoreCredit(customerId, amount)
        val customer = customerDao.getById(customerId)
        transactionDao.insert(
            LoyaltyTransaction(
                customerId = customerId,
                type = "CREDIT_ADD",
                creditDelta = amount,
                balancePoints = customer?.loyaltyPoints ?: 0,
                balanceCredit = customer?.storeCredit ?: 0.0,
                description = description
            )
        )
    }

    /**
     * Converts points into store credit at the configured rate. Returns the credit added. Callers
     * pass the number of points to burn; more than the balance is clamped.
     */
    suspend fun redeemPoints(customerId: Long, points: Int): Double {
        if (customerId <= 0 || points <= 0) return 0.0
        val customer = customerDao.getById(customerId) ?: return 0.0
        val burn = minOf(points, customer.loyaltyPoints)
        if (burn <= 0) return 0.0
        val credit = burn * redeemValue()
        customerDao.addLoyaltyPoints(customerId, -burn)
        customerDao.addStoreCredit(customerId, credit)
        val updated = customerDao.getById(customerId)
        transactionDao.insert(
            LoyaltyTransaction(
                customerId = customerId,
                type = "REDEEM",
                pointsDelta = -burn,
                creditDelta = credit,
                balancePoints = updated?.loyaltyPoints ?: 0,
                balanceCredit = updated?.storeCredit ?: 0.0,
                description = "Redeemed $burn points for credit"
            )
        )
        return credit
    }

    /**
     * Reverses points a customer earned on an amount that was later refunded. Never drives the
     * balance negative - the floor is the points still on hand.
     */
    suspend fun clawbackPoints(customerId: Long, returnId: Long, amount: Double) {
        if (customerId <= 0 || amount <= 0.0) return
        val customer = customerDao.getById(customerId) ?: return
        val burn = minOf(floor(amount * pointsPerUnit()).toInt(), customer.loyaltyPoints)
        if (burn <= 0) return
        customerDao.addLoyaltyPoints(customerId, -burn)
        val updated = customerDao.getById(customerId)
        transactionDao.insert(
            LoyaltyTransaction(
                customerId = customerId,
                type = "ADJUST",
                pointsDelta = -burn,
                balancePoints = updated?.loyaltyPoints ?: 0,
                balanceCredit = updated?.storeCredit ?: 0.0,
                referenceType = "RETURN",
                referenceId = returnId,
                description = "Points reversed on return"
            )
        )
    }
}
