package com.example.lumipos.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Client-mode outbound queue: a sale that could not be delivered to the master tablet yet.
 * Flushed on app start and after every new sale; rows are deleted only once the master ACKs.
 */
@Entity(tableName = "sync_outbox")
data class SyncOutbox(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Gson-serialized [com.example.lumipos.sync.SyncMessage] of type SALE. */
    val payload: String,
    val createdAt: Long = System.currentTimeMillis(),
    val attempts: Int = 0
)
