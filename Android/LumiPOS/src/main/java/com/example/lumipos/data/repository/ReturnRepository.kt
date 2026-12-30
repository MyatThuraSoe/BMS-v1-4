package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.ReturnDao
import com.example.lumipos.data.local.dao.ReturnItemDao
import com.example.lumipos.data.local.entity.Return
import com.example.lumipos.data.local.entity.ReturnItem

class ReturnRepository(
    private val returnDao: ReturnDao,
    private val returnItemDao: ReturnItemDao
) {
    val allReturns: LiveData<List<Return>> = returnDao.getAll()

    suspend fun insert(returnEntity: Return): Long = returnDao.insert(returnEntity)
    suspend fun insertItems(items: List<ReturnItem>) = returnItemDao.insertAll(items)
    suspend fun getById(id: Long): Return? = returnDao.getById(id)
    suspend fun getBySaleId(saleId: Long): List<Return> = returnDao.getBySaleId(saleId)
    suspend fun getAllList(): List<Return> = returnDao.getAllList()
    suspend fun getItems(returnId: Long): List<ReturnItem> = returnItemDao.getByReturnId(returnId)
}
