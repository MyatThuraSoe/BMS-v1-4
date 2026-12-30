package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.SaleDao
import com.example.lumipos.data.local.dao.SaleItemDao
import com.example.lumipos.data.local.entity.Sale
import com.example.lumipos.data.local.entity.SaleItem
import com.example.lumipos.data.local.dao.ProductSalesCount

class SaleRepository(
    private val saleDao: SaleDao,
    private val saleItemDao: SaleItemDao
) {
    val allSales: LiveData<List<Sale>> = saleDao.getAll()

    fun getByIdLive(id: Long): LiveData<Sale?> = saleDao.getByIdLive(id)
    fun getByInvoiceNumberLive(invoiceNumber: String): LiveData<Sale?> = saleDao.getByInvoiceNumberLive(invoiceNumber)
    fun getByCustomer(customerId: Long): LiveData<List<Sale>> = saleDao.getByCustomer(customerId)
    fun getByDateRangeLive(startDate: Long, endDate: Long): LiveData<List<Sale>> = saleDao.getByDateRangeLive(startDate, endDate)
    fun getRecent(limit: Int): LiveData<List<Sale>> = saleDao.getRecent(limit)
    fun getTotalRevenue(startDate: Long, endDate: Long): LiveData<Double?> = saleDao.getTotalRevenue(startDate, endDate)
    fun getTransactionCount(startDate: Long, endDate: Long): LiveData<Int> = saleDao.getTransactionCount(startDate, endDate)
    fun getTotalTax(startDate: Long, endDate: Long): LiveData<Double?> = saleDao.getTotalTax(startDate, endDate)
    fun getTotalDiscount(startDate: Long, endDate: Long): LiveData<Double?> = saleDao.getTotalDiscount(startDate, endDate)

    suspend fun getAllList(): List<Sale> = saleDao.getAllList()
    suspend fun getById(id: Long): Sale? = saleDao.getById(id)
    suspend fun getByInvoiceNumber(invoiceNumber: String): Sale? = saleDao.getByInvoiceNumber(invoiceNumber)
    suspend fun getByCustomerList(customerId: Long): List<Sale> = saleDao.getByCustomerList(customerId)
    suspend fun getByDateRange(startDate: Long, endDate: Long): List<Sale> = saleDao.getByDateRange(startDate, endDate)
    suspend fun getCashSalesTotal(startDate: Long, endDate: Long): Double? = saleDao.getCashSalesTotal(startDate, endDate)
    suspend fun getTotalSpentByCustomer(customerId: Long): Double? = saleDao.getTotalSpentByCustomer(customerId)

    /** Unpaid credit balance for a customer; 0.0 when they owe nothing. */
    suspend fun getOutstandingByCustomer(customerId: Long): Double =
        saleDao.getOutstandingByCustomer(customerId) ?: 0.0

    suspend fun insert(sale: Sale): Long = saleDao.insert(sale)
    suspend fun update(sale: Sale) = saleDao.update(sale)
    suspend fun delete(sale: Sale) = saleDao.delete(sale)

    suspend fun getItemsBySaleId(saleId: Long): List<SaleItem> = saleItemDao.getBySaleIdList(saleId)

    suspend fun getItemsBySaleIds(saleIds: List<Long>): List<SaleItem> = saleItemDao.getBySaleIds(saleIds)
    fun getItemsBySaleIdLive(saleId: Long): LiveData<List<SaleItem>> = saleItemDao.getBySaleId(saleId)
    suspend fun insertItems(items: List<SaleItem>) = saleItemDao.insertAll(items)
    suspend fun getTopSoldProductIds(): List<ProductSalesCount> = saleItemDao.getTopSoldProductIds()
    suspend fun getProductIdsSoldSince(cutoff: Long): List<Long> = saleItemDao.getProductIdsSoldSince(cutoff)
    suspend fun getLastSoldDates(): List<com.example.lumipos.data.local.dao.ProductLastSale> =
        saleItemDao.getLastSoldDates()
}
