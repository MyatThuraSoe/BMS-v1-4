package com.example.lumipos.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.lumipos.data.local.entity.Expense

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY expenseDate DESC")
    fun getAll(): LiveData<List<Expense>>

    @Query("SELECT * FROM expenses ORDER BY expenseDate DESC")
    suspend fun getAllList(): List<Expense>

    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getById(id: Long): Expense?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: Expense): Long

    @Update
    suspend fun update(expense: Expense)

    @Delete
    suspend fun delete(expense: Expense)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM expenses WHERE expenseDate BETWEEN :startDate AND :endDate ORDER BY expenseDate DESC")
    suspend fun getByDateRange(startDate: Long, endDate: Long): List<Expense>

    @Query("SELECT SUM(amount) FROM expenses WHERE expenseDate BETWEEN :startDate AND :endDate")
    suspend fun getTotalExpenses(startDate: Long, endDate: Long): Double?

    /** Input tax paid on expenses in a period; feeds the tax liability report. */
    @Query("SELECT SUM(taxAmount) FROM expenses WHERE expenseDate BETWEEN :startDate AND :endDate")
    suspend fun getTaxPaid(startDate: Long, endDate: Long): Double?
}
