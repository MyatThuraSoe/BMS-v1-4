package com.example.lumipos.data.local.dao

import androidx.lifecycle.LiveData
import androidx.paging.PagingSource
import androidx.room.*
import com.example.lumipos.data.local.entity.Sale
import com.example.lumipos.data.local.entity.SaleItem

@Dao
interface SaleDao {
    @Query("SELECT * FROM sales ORDER BY saleDate DESC")
    fun getAll(): LiveData<List<Sale>>

    @Query("SELECT * FROM sales ORDER BY saleDate DESC")
    suspend fun getAllList(): List<Sale>

    @Query("SELECT * FROM sales WHERE id = :id")
    suspend fun getById(id: Long): Sale?

    @Query("SELECT * FROM sales WHERE id = :id")
    fun getByIdLive(id: Long): LiveData<Sale?>

    @Query("SELECT * FROM sales WHERE invoiceNumber = :invoiceNumber")
    suspend fun getByInvoiceNumber(invoiceNumber: String): Sale?

    @Query("SELECT * FROM sales WHERE invoiceNumber = :invoiceNumber")
    fun getByInvoiceNumberLive(invoiceNumber: String): LiveData<Sale?>

    @Query("SELECT * FROM sales WHERE customerId = :customerId ORDER BY saleDate DESC")
    fun getByCustomer(customerId: Long): LiveData<List<Sale>>

    @Query("SELECT * FROM sales WHERE customerId = :customerId ORDER BY saleDate DESC")
    suspend fun getByCustomerList(customerId: Long): List<Sale>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(sale: Sale): Long

    @Update
    suspend fun update(sale: Sale)

    @Delete
    suspend fun delete(sale: Sale)

    @Query("SELECT * FROM sales WHERE saleDate BETWEEN :startDate AND :endDate AND isVoided = 0 ORDER BY saleDate DESC")
    suspend fun getByDateRange(startDate: Long, endDate: Long): List<Sale>

    @Query("SELECT * FROM sales WHERE saleDate BETWEEN :startDate AND :endDate AND isVoided = 0 ORDER BY saleDate DESC")
    fun getByDateRangeLive(startDate: Long, endDate: Long): LiveData<List<Sale>>

    @Query("SELECT * FROM sales ORDER BY saleDate DESC")
    fun getPaged(): PagingSource<Int, Sale>

    @Query("SELECT * FROM sales WHERE saleDate BETWEEN :startDate AND :endDate AND isVoided = 0 ORDER BY saleDate DESC")
    fun getByDateRangePaged(startDate: Long, endDate: Long): PagingSource<Int, Sale>

    @Query("SELECT * FROM sales WHERE isVoided = 0 ORDER BY saleDate DESC LIMIT :limit")
    fun getRecent(limit: Int): LiveData<List<Sale>>

    @Query("SELECT SUM(totalAmount) FROM sales WHERE saleDate BETWEEN :startDate AND :endDate AND isVoided = 0")
    fun getTotalRevenue(startDate: Long, endDate: Long): LiveData<Double?>

    @Query("SELECT COUNT(*) FROM sales WHERE saleDate BETWEEN :startDate AND :endDate AND isVoided = 0")
    fun getTransactionCount(startDate: Long, endDate: Long): LiveData<Int>

    @Query("SELECT SUM(totalAmount) FROM sales WHERE saleDate BETWEEN :startDate AND :endDate AND isVoided = 0 AND paymentMethod = 'CASH'")
    suspend fun getCashSalesTotal(startDate: Long, endDate: Long): Double?

    @Query("SELECT SUM(taxAmount) FROM sales WHERE saleDate BETWEEN :startDate AND :endDate AND isVoided = 0")
    fun getTotalTax(startDate: Long, endDate: Long): LiveData<Double?>

    @Query("SELECT SUM(discountAmount) FROM sales WHERE saleDate BETWEEN :startDate AND :endDate AND isVoided = 0")
    fun getTotalDiscount(startDate: Long, endDate: Long): LiveData<Double?>

    @Query("SELECT SUM(totalAmount - amountRefunded) FROM sales WHERE customerId = :customerId AND isVoided = 0")
    suspend fun getTotalSpentByCustomer(customerId: Long): Double?

    @Query("UPDATE sales SET amountRefunded = amountRefunded + :amount WHERE id = :saleId")
    suspend fun addRefund(saleId: Long, amount: Double)

    /**
     * Unpaid balance the customer still owes across every credit sale.
     *
     * Mirrors the definition AccountsReceivableViewModel uses for its outstanding list
     * (credit sales that are neither voided nor fully paid), so the credit limit shown at
     * checkout and the balance shown on the AR screen can never disagree.
     * SUM() over no rows returns NULL, hence the nullable Double.
     */
    @Query(
        "SELECT SUM(totalAmount - amountPaid) FROM sales " +
            "WHERE customerId = :customerId AND isVoided = 0 AND saleType = 'CREDIT' " +
            "AND paymentStatus != 'PAID'"
    )
    suspend fun getOutstandingByCustomer(customerId: Long): Double?
}

@Dao
interface SaleItemDao {
    @Query("SELECT * FROM sale_items WHERE saleId = :saleId")
    fun getBySaleId(saleId: Long): LiveData<List<SaleItem>>

    @Query("SELECT * FROM sale_items WHERE saleId = :saleId")
    suspend fun getBySaleIdList(saleId: Long): List<SaleItem>

    @Query("SELECT * FROM sale_items WHERE saleId IN (:saleIds)")
    suspend fun getBySaleIds(saleIds: List<Long>): List<SaleItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SaleItem>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: SaleItem): Long

    @Delete
    suspend fun delete(item: SaleItem)

    @Query("SELECT productId, SUM(quantity) as totalQty FROM sale_items GROUP BY productId ORDER BY totalQty DESC LIMIT 8")
    suspend fun getTopSoldProductIds(): List<ProductSalesCount>

    @Query("UPDATE sale_items SET quantityRefunded = quantityRefunded + :qty WHERE id = :itemId")
    suspend fun addRefundedQuantity(itemId: Long, qty: Int)

    /** Product ids that appear on any non-voided sale since [cutoff]; feeds the dead-stock report. */
    @Query(
        "SELECT DISTINCT si.productId FROM sale_items si " +
            "INNER JOIN sales s ON s.id = si.saleId " +
            "WHERE s.isVoided = 0 AND s.saleDate >= :cutoff"
    )
    suspend fun getProductIdsSoldSince(cutoff: Long): List<Long>

    /** Most recent non-voided sale date per product; drives "last sold" on the dead-stock report. */
    @Query(
        "SELECT si.productId AS productId, MAX(s.saleDate) AS lastSoldAt " +
            "FROM sale_items si INNER JOIN sales s ON s.id = si.saleId " +
            "WHERE s.isVoided = 0 GROUP BY si.productId"
    )
    suspend fun getLastSoldDates(): List<ProductLastSale>
}

data class ProductSalesCount(
    val productId: Long,
    val totalQty: Int
)

data class ProductLastSale(
    val productId: Long,
    val lastSoldAt: Long
)
