package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.ShiftDao
import com.example.lumipos.data.local.entity.Shift

class ShiftRepository(private val shiftDao: ShiftDao) {
    val allShifts: LiveData<List<Shift>> = shiftDao.getAll()
    val currentShift: LiveData<Shift?> = shiftDao.getCurrentShift()
    fun getRecent(limit: Int): LiveData<List<Shift>> = shiftDao.getRecent(limit)
    fun getByIdLive(id: Long): LiveData<Shift?> = shiftDao.getByIdLive(id)

    suspend fun getCurrentShiftSync(): Shift? = shiftDao.getCurrentShiftSync()
    suspend fun getById(id: Long): Shift? = shiftDao.getById(id)
    suspend fun getAllList(): List<Shift> = shiftDao.getAllList()
    suspend fun insert(shift: Shift): Long = shiftDao.insert(shift)
    suspend fun update(shift: Shift) = shiftDao.update(shift)
    suspend fun closeShift(id: Long, closingTime: Long, closingAmount: Double, notes: String, variance: Double, expected: Double) =
        shiftDao.closeShift(id, closingTime, closingAmount, notes, variance, expected)
    suspend fun getCashSalesForShift(shiftId: Long): Double? = shiftDao.getCashSalesForShift(shiftId)
}
