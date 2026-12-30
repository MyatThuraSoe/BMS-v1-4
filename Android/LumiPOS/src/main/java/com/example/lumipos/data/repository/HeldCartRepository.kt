package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.HeldCartDao
import com.example.lumipos.data.local.entity.HeldCart

class HeldCartRepository(private val dao: HeldCartDao) {
    fun getAll(): LiveData<List<HeldCart>> = dao.getAll()
    suspend fun getAllSync(): List<HeldCart> = dao.getAllSync()
    suspend fun insert(heldCart: HeldCart): Long = dao.insert(heldCart)
    suspend fun delete(heldCart: HeldCart) = dao.delete(heldCart)
    suspend fun deleteById(id: Long) = dao.deleteById(id)
}
