package com.example.lumipos.data.repository

import com.example.lumipos.data.local.dao.ProductBundleDao
import com.example.lumipos.data.local.entity.ProductBundleItem

class ProductBundleRepository(private val dao: ProductBundleDao) {
    suspend fun getByBundle(bundleId: Long): List<ProductBundleItem> = dao.getByBundle(bundleId)
    suspend fun getByBundles(bundleIds: List<Long>): List<ProductBundleItem> =
        if (bundleIds.isEmpty()) emptyList() else dao.getByBundles(bundleIds)
    suspend fun replace(bundleId: Long, items: List<ProductBundleItem>) {
        dao.deleteByBundle(bundleId)
        if (items.isNotEmpty()) dao.insertAll(items)
    }
    suspend fun save(bundleId: Long, items: List<ProductBundleItem>) = replace(bundleId, items)
    suspend fun deleteByBundle(bundleId: Long) = dao.deleteByBundle(bundleId)
}
