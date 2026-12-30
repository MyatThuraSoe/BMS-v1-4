package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@Entity(tableName = "held_carts")
data class HeldCart(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val customerId: Long? = null,
    val customerName: String = "Walk-in",
    val heldAt: Long = System.currentTimeMillis(),
    val cartJson: String = ""
)

data class HeldCartItem(
    val productId: Long,
    val name: String,
    val sku: String = "",
    val price: Double = 0.0,
    val costPrice: Double = 0.0,
    val quantity: Int = 1,
    val stockQuantity: Int = 0,
    val imageBytes: String? = null,
    val categoryId: Long = 0
)

object HeldCartSerializer {
    private val gson = Gson()
    fun serialize(items: List<HeldCartItem>): String = gson.toJson(items)
    fun deserialize(json: String): List<HeldCartItem> {
        if (json.isBlank()) return emptyList()
        val type = object : TypeToken<List<HeldCartItem>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }
}

