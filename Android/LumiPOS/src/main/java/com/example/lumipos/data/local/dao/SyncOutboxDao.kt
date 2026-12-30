package com.example.lumipos.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.lumipos.data.local.entity.SyncOutbox

@Dao
interface SyncOutboxDao {

    @Insert
    suspend fun insert(item: SyncOutbox): Long

    @Query("SELECT * FROM sync_outbox ORDER BY id ASC LIMIT :limit")
    suspend fun peek(limit: Int): List<SyncOutbox>

    @Query("DELETE FROM sync_outbox WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("UPDATE sync_outbox SET attempts = attempts + 1 WHERE id = :id")
    suspend fun bumpAttempts(id: Long)

    @Query("SELECT COUNT(*) FROM sync_outbox")
    suspend fun count(): Int
}
