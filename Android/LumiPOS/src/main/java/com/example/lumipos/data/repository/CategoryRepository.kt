package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.CategoryDao
import com.example.lumipos.data.local.entity.Category

class CategoryRepository(private val categoryDao: CategoryDao) {
    val allCategories: LiveData<List<Category>> = categoryDao.getAll()
    val count: LiveData<Int> = categoryDao.getCount()

    suspend fun getAllList(): List<Category> = categoryDao.getAllList()
    suspend fun getById(id: Long): Category? = categoryDao.getById(id)
    suspend fun insert(category: Category): Long = categoryDao.insert(category)
    suspend fun update(category: Category) = categoryDao.update(category)
    suspend fun delete(category: Category) = categoryDao.delete(category)
    suspend fun deleteById(id: Long) = categoryDao.deleteById(id)
    suspend fun getCountSync(): Int = categoryDao.getCountSync()
}
