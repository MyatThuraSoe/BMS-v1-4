package com.example.lumipos.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.lumipos.data.local.entity.ProductBundleItem

@Dao
interface ProductBundleDao {
    @Query("SELECT * FROM product_bundle_items WHERE bundleProductId = :bundleId")
    suspend fun getByBundle(bundleId: Long): List<ProductBundleItem>

    @Query("SELECT * FROM product_bundle_items WHERE bundleProductId IN (:bundleIds)")
    suspend fun getByBundles(bundleIds: List<Long>): List<ProductBundleItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ProductBundleItem>)

    @Query("DELETE FROM product_bundle_items WHERE bundleProductId = :bundleId")
    suspend fun deleteByBundle(bundleId: Long)
}
