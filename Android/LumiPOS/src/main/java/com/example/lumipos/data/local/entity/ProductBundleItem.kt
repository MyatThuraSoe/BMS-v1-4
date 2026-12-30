package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One component of a composite/kit ("bundle") product.
 *
 * Selling one [bundleProductId] deducts [quantity] of [componentProductId] from stock. The bundle
 * product itself carries no stock of its own.
 */
@Entity(
    tableName = "product_bundle_items",
    indices = [Index("bundleProductId"), Index("componentProductId")]
)
data class ProductBundleItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bundleProductId: Long,
    val componentProductId: Long,
    val componentName: String = "",
    val quantity: Int = 1
)
