package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.ArPaymentDao
import com.example.lumipos.data.local.entity.ArPayment

class ArPaymentRepository(private val arPaymentDao: ArPaymentDao) {
    val allPayments: LiveData<List<ArPayment>> = arPaymentDao.getAll()

    fun getBySaleId(saleId: Long): LiveData<List<ArPayment>> = arPaymentDao.getBySaleId(saleId)
    fun getByCustomerId(customerId: Long): LiveData<List<ArPayment>> = arPaymentDao.getByCustomerId(customerId)

    suspend fun getBySaleIdList(saleId: Long): List<ArPayment> = arPaymentDao.getBySaleIdList(saleId)
    suspend fun getByCustomerIdList(customerId: Long): List<ArPayment> = arPaymentDao.getByCustomerIdList(customerId)
    suspend fun getTotalPaidForSale(saleId: Long): Double? = arPaymentDao.getTotalPaidForSale(saleId)
    suspend fun insert(payment: ArPayment): Long = arPaymentDao.insert(payment)
}
