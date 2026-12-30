package com.example.lumipos.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.lumipos.data.local.entity.AuditLog

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAll(): LiveData<List<AuditLog>>

    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    suspend fun getAllList(): List<AuditLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: AuditLog): Long

    @Query("SELECT * FROM audit_logs WHERE action LIKE '%' || :action || '%' ORDER BY timestamp DESC")
    fun getByAction(action: String): LiveData<List<AuditLog>>

    @Query("DELETE FROM audit_logs")
    suspend fun deleteAll()
}
