package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.SupplierDao
import com.example.lumipos.data.local.entity.Supplier

class SupplierRepository(private val supplierDao: SupplierDao) {
    val allSuppliers: LiveData<List<Supplier>> = supplierDao.getAll()
    val count: LiveData<Int> = supplierDao.getCount()

    fun search(query: String): LiveData<List<Supplier>> = supplierDao.search(query)
    fun getByIdLive(id: Long): LiveData<Supplier?> = supplierDao.getByIdLive(id)

    suspend fun getAllList(): List<Supplier> = supplierDao.getAllList()
    suspend fun getById(id: Long): Supplier? = supplierDao.getById(id)
    suspend fun insert(supplier: Supplier): Long = supplierDao.insert(supplier)
    suspend fun update(supplier: Supplier) = supplierDao.update(supplier)
    suspend fun delete(supplier: Supplier) = supplierDao.delete(supplier)
    suspend fun deleteById(id: Long) = supplierDao.deleteById(id)
}
