package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.lumipos.data.local.ImageConverter

@Entity(tableName = "products")
@TypeConverters(ImageConverter::class)
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sku: String,
    val unit: String = "",
    val description: String = "",
    val unitPrice: Double,
    val costPrice: Double = 0.0,
    val stockQuantity: Int = 0,
    val minStockLevel: Int = 10,
    val categoryId: Long = 0,
    val categoryName: String = "",
    val imageBytes: ByteArray? = null,
    val thumbnailBytes: ByteArray? = null,
    val isActive: Boolean = true,
    /**
     * A composite/kit product. Its own stock is virtual: availability comes from its
     * [ProductBundleItem] components and a sale deducts the components, not this row.
     */
    val isBundle: Boolean = false,
    /** Free-form batch/lot number for the current stock. */
    val batchNumber: String = "",
    /** Expiry date of the current stock (epoch millis); null when the product does not expire. */
    val expiryDate: Long? = null,
    /** Optional B2B price for WHOLESALE-tier customers; falls back to [unitPrice] when null. */
    val wholesalePrice: Double? = null,
    /** Optional B2B price for VIP-tier customers; falls back to [unitPrice] when null. */
    val vipPrice: Double? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * The price a customer on [tier] pays. Each tier has its own optional price so a shop can run
     * wholesale pricing on only some products; anything unset falls back to the retail price.
     */
    fun priceForTier(tier: String?): Double = when (tier) {
        Customer.TIER_WHOLESALE -> wholesalePrice ?: unitPrice
        Customer.TIER_VIP -> vipPrice ?: unitPrice
        else -> unitPrice
    }

    val isExpired: Boolean
        get() = expiryDate != null && expiryDate < System.currentTimeMillis()

    /** True when [expiryDate] falls within [days] days from now (and is not already expired). */
    fun isExpiringWithin(days: Int): Boolean {
        val expiry = expiryDate ?: return false
        val now = System.currentTimeMillis()
        return expiry >= now && expiry <= now + days.toLong() * 24L * 60L * 60L * 1000L
    }

    val stockStatus: String
        get() = when {
            stockQuantity <= 0 -> "OUT_OF_STOCK"
            stockQuantity <= minStockLevel -> "LOW_STOCK"
            else -> "IN_STOCK"
        }

    val stockValue: Double get() = stockQuantity * unitPrice

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Product) return false
        return id == other.id && name == other.name && sku == other.sku &&
                unitPrice == other.unitPrice && stockQuantity == other.stockQuantity &&
                imageBytes.contentEquals(other.imageBytes)
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + name.hashCode()
        result = 31 * result + sku.hashCode()
        result = 31 * result + unitPrice.hashCode()
        result = 31 * result + stockQuantity.hashCode()
        result = 31 * result + (imageBytes?.contentHashCode() ?: 0)
        return result
    }
}
