package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.SafeDropDao
import com.example.lumipos.data.local.entity.SafeDrop

class SafeDropRepository(private val safeDropDao: SafeDropDao) {

    fun getByShift(shiftId: Long): LiveData<List<SafeDrop>> = safeDropDao.getByShift(shiftId)

    suspend fun insert(drop: SafeDrop): Long = safeDropDao.insert(drop)

    suspend fun getTotalForShift(shiftId: Long): Double = safeDropDao.getTotalForShift(shiftId) ?: 0.0
}
