package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.PromotionDao
import com.example.lumipos.data.local.entity.Promotion

class PromotionRepository(private val dao: PromotionDao) {
    val allPromotions: LiveData<List<Promotion>> = dao.getAll()

    suspend fun getActive(): List<Promotion> = dao.getActive()
    suspend fun getAllList(): List<Promotion> = dao.getAllList()
    suspend fun getById(id: Long): Promotion? = dao.getById(id)
    suspend fun insert(promotion: Promotion): Long = dao.insert(promotion)
    suspend fun update(promotion: Promotion) = dao.update(promotion)
    suspend fun delete(promotion: Promotion) = dao.delete(promotion)
}
