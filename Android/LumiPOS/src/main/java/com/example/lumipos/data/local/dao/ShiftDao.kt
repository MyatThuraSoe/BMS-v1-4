package com.example.lumipos.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.lumipos.data.local.entity.Shift

@Dao
interface ShiftDao {
    @Query("SELECT * FROM shifts ORDER BY openingTime DESC")
    fun getAll(): LiveData<List<Shift>>

    @Query("SELECT * FROM shifts ORDER BY openingTime DESC")
    suspend fun getAllList(): List<Shift>

    @Query("SELECT * FROM shifts WHERE id = :id")
    suspend fun getById(id: Long): Shift?

    @Query("SELECT * FROM shifts WHERE id = :id")
    fun getByIdLive(id: Long): LiveData<Shift?>

    @Query("SELECT * FROM shifts WHERE status = 'OPEN' LIMIT 1")
    fun getCurrentShift(): LiveData<Shift?>

    @Query("SELECT * FROM shifts WHERE status = 'OPEN' LIMIT 1")
    suspend fun getCurrentShiftSync(): Shift?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(shift: Shift): Long

    @Update
    suspend fun update(shift: Shift)

    @Query("UPDATE shifts SET status = 'CLOSED', closingTime = :closingTime, closingAmount = :closingAmount, notes = :notes, variance = :variance, expectedAmount = :expected WHERE id = :id")
    suspend fun closeShift(id: Long, closingTime: Long, closingAmount: Double, notes: String, variance: Double, expected: Double)

    @Query("SELECT SUM(totalAmount) FROM sales WHERE shiftId = :shiftId AND isVoided = 0 AND paymentMethod = 'CASH'")
    suspend fun getCashSalesForShift(shiftId: Long): Double?

    @Query("SELECT * FROM shifts ORDER BY openingTime DESC LIMIT :limit")
    fun getRecent(limit: Int): LiveData<List<Shift>>

    @Query("SELECT * FROM shifts WHERE openingTime BETWEEN :startDate AND :endDate ORDER BY openingTime DESC")
    suspend fun getByDateRange(startDate: Long, endDate: Long): List<Shift>
}
