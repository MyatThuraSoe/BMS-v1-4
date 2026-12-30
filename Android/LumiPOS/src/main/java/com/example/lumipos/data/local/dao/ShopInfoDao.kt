package com.example.lumipos.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.lumipos.data.local.entity.ShopInfo

@Dao
interface ShopInfoDao {
    @Query("SELECT * FROM shop_info WHERE id = 1")
    fun get(): LiveData<ShopInfo?>

    @Query("SELECT * FROM shop_info WHERE id = 1")
    suspend fun getSync(): ShopInfo?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(shopInfo: ShopInfo)
}
