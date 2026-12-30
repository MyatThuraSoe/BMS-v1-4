package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.lumipos.data.local.ImageConverter

@Entity(tableName = "shop_info")
@TypeConverters(ImageConverter::class)
data class ShopInfo(
    @PrimaryKey val id: Int = 1,
    val shopName: String = "My Shop",
    val address: String = "",
    val phone: String = "",
    val email: String = "",
    val taxPercentage: Double = 0.0,
    val currency: String = "Ks",
    val logoBytes: ByteArray? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ShopInfo) return false
        return id == other.id && shopName == other.shopName && logoBytes.contentEquals(other.logoBytes)
    }

    override fun hashCode(): Int {
        var result = id
        result = 31 * result + shopName.hashCode()
        result = 31 * result + (logoBytes?.contentHashCode() ?: 0)
        return result
    }
}
