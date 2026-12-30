package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val username: String = "",
    val action: String,
    val entityType: String = "",
    val entityId: Long = 0,
    val description: String = ""
)
