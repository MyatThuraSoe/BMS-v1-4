package com.example.lumipos.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.lumipos.data.local.entity.Customer

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY firstName, lastName")
    fun getAll(): LiveData<List<Customer>>

    @Query("SELECT * FROM customers ORDER BY firstName, lastName")
    suspend fun getAllList(): List<Customer>

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun getById(id: Long): Customer?

    @Query("SELECT * FROM customers WHERE id = :id")
    fun getByIdLive(id: Long): LiveData<Customer?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(customer: Customer): Long

    @Update
    suspend fun update(customer: Customer)

    @Delete
    suspend fun delete(customer: Customer)

    @Query("DELETE FROM customers WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("""
        SELECT * FROM customers
        WHERE firstName LIKE '%' || :query || '%'
        OR lastName LIKE '%' || :query || '%'
        OR phone LIKE '%' || :query || '%'
        OR email LIKE '%' || :query || '%'
        ORDER BY firstName, lastName
    """)
    fun search(query: String): LiveData<List<Customer>>

    @Query("""
        SELECT * FROM customers
        WHERE firstName LIKE '%' || :query || '%'
        OR lastName LIKE '%' || :query || '%'
        OR phone LIKE '%' || :query || '%'
        ORDER BY firstName, lastName
    """)
    suspend fun searchList(query: String): List<Customer>

    @Query("SELECT DISTINCT city FROM customers WHERE city != '' ORDER BY city")
    fun getCities(): LiveData<List<String>>

    @Query("SELECT COUNT(*) FROM customers")
    fun getCount(): LiveData<Int>

    @Query("UPDATE customers SET loyaltyPoints = loyaltyPoints + :delta WHERE id = :customerId")
    suspend fun addLoyaltyPoints(customerId: Long, delta: Int)

    @Query("UPDATE customers SET storeCredit = storeCredit + :delta WHERE id = :customerId")
    suspend fun addStoreCredit(customerId: Long, delta: Double)
}
