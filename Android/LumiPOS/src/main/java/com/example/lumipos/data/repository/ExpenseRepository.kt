package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.ExpenseDao
import com.example.lumipos.data.local.entity.Expense

class ExpenseRepository(private val expenseDao: ExpenseDao) {
    val allExpenses: LiveData<List<Expense>> = expenseDao.getAll()

    suspend fun getAllList(): List<Expense> = expenseDao.getAllList()
    suspend fun getById(id: Long): Expense? = expenseDao.getById(id)
    suspend fun getByDateRange(startDate: Long, endDate: Long): List<Expense> = expenseDao.getByDateRange(startDate, endDate)
    suspend fun getTotalExpenses(startDate: Long, endDate: Long): Double? = expenseDao.getTotalExpenses(startDate, endDate)
    suspend fun insert(expense: Expense): Long = expenseDao.insert(expense)
    suspend fun update(expense: Expense) = expenseDao.update(expense)
    suspend fun delete(expense: Expense) = expenseDao.delete(expense)
}
