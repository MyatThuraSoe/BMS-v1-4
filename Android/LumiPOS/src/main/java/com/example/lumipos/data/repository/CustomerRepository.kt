package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.CustomerDao
import com.example.lumipos.data.local.entity.Customer

class CustomerRepository(private val customerDao: CustomerDao) {
    val allCustomers: LiveData<List<Customer>> = customerDao.getAll()
    val cities: LiveData<List<String>> = customerDao.getCities()
    val count: LiveData<Int> = customerDao.getCount()

    fun search(query: String): LiveData<List<Customer>> = customerDao.search(query)
    fun getByIdLive(id: Long): LiveData<Customer?> = customerDao.getByIdLive(id)

    suspend fun getAllList(): List<Customer> = customerDao.getAllList()
    suspend fun getById(id: Long): Customer? = customerDao.getById(id)
    suspend fun searchList(query: String): List<Customer> = customerDao.searchList(query)
    suspend fun insert(customer: Customer): Long = customerDao.insert(customer)
    suspend fun update(customer: Customer) = customerDao.update(customer)
    suspend fun delete(customer: Customer) = customerDao.delete(customer)
    suspend fun deleteById(id: Long) = customerDao.deleteById(id)
}
