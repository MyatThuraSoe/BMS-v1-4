package com.example.lumipos.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.lumipos.data.local.entity.Supplier

@Dao
interface SupplierDao {
    @Query("SELECT * FROM suppliers ORDER BY name")
    fun getAll(): LiveData<List<Supplier>>

    @Query("SELECT * FROM suppliers ORDER BY name")
    suspend fun getAllList(): List<Supplier>

    @Query("SELECT * FROM suppliers WHERE id = :id")
    suspend fun getById(id: Long): Supplier?

    @Query("SELECT * FROM suppliers WHERE id = :id")
    fun getByIdLive(id: Long): LiveData<Supplier?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(supplier: Supplier): Long

    @Update
    suspend fun update(supplier: Supplier)

    @Delete
    suspend fun delete(supplier: Supplier)

    @Query("DELETE FROM suppliers WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("""
        SELECT * FROM suppliers
        WHERE name LIKE '%' || :query || '%'
        OR contactPerson LIKE '%' || :query || '%'
        OR phone LIKE '%' || :query || '%'
        ORDER BY name
    """)
    fun search(query: String): LiveData<List<Supplier>>

    @Query("SELECT COUNT(*) FROM suppliers")
    fun getCount(): LiveData<Int>
}
