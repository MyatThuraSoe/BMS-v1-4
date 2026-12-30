package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.ShopInfoDao
import com.example.lumipos.data.local.dao.ReceiptCustomizationDao
import com.example.lumipos.data.local.dao.SettingDao
import com.example.lumipos.data.local.entity.ShopInfo
import com.example.lumipos.data.local.entity.ReceiptCustomization
import com.example.lumipos.data.local.entity.Setting

class ShopInfoRepository(
    private val shopInfoDao: ShopInfoDao,
    private val receiptCustomizationDao: ReceiptCustomizationDao,
    private val settingDao: SettingDao
) {
    val shopInfo: LiveData<ShopInfo?> = shopInfoDao.get()
    val receiptCustomization: LiveData<ReceiptCustomization?> = receiptCustomizationDao.get()
    val allSettings: LiveData<List<Setting>> = settingDao.getAll()

    fun getSetting(key: String): LiveData<Setting?> = settingDao.getByKey(key)

    suspend fun getShopInfoSync(): ShopInfo? = shopInfoDao.getSync()
    suspend fun updateShopInfo(shopInfo: ShopInfo) = shopInfoDao.insertOrUpdate(shopInfo)
    suspend fun getReceiptCustomizationSync(): ReceiptCustomization? = receiptCustomizationDao.getSync()
    suspend fun updateReceiptCustomization(customization: ReceiptCustomization) = receiptCustomizationDao.insertOrUpdate(customization)
    suspend fun getSettingValue(key: String): String? = settingDao.getValue(key)
    suspend fun setSetting(key: String, value: String) = settingDao.insert(Setting(key, value))
}
