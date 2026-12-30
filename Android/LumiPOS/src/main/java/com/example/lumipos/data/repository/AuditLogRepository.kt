package com.example.lumipos.data.repository

import androidx.lifecycle.LiveData
import com.example.lumipos.data.local.dao.AuditLogDao
import com.example.lumipos.data.local.entity.AuditLog

class AuditLogRepository(private val auditLogDao: AuditLogDao) {
    val allLogs: LiveData<List<AuditLog>> = auditLogDao.getAll()

    fun getByAction(action: String): LiveData<List<AuditLog>> = auditLogDao.getByAction(action)

    suspend fun getAllList(): List<AuditLog> = auditLogDao.getAllList()
    suspend fun insert(log: AuditLog): Long = auditLogDao.insert(log)
    suspend fun deleteAll() = auditLogDao.deleteAll()
}
