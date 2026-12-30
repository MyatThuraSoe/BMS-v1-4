package com.example.lumipos.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.lumipos.data.local.entity.SafeDrop

@Dao
interface SafeDropDao {

    @Insert
    suspend fun insert(drop: SafeDrop): Long

    @Query("SELECT * FROM safe_drops WHERE shiftId = :shiftId ORDER BY createdAt DESC")
    fun getByShift(shiftId: Long): LiveData<List<SafeDrop>>

    /** Total skimmed from the drawer during a shift; null when there were no drops. */
    @Query("SELECT SUM(amount) FROM safe_drops WHERE shiftId = :shiftId")
    suspend fun getTotalForShift(shiftId: Long): Double?
}
