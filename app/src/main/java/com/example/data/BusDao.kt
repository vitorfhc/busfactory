package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BusDao {
    @Query("SELECT * FROM buses ORDER BY timestamp DESC")
    fun getAllBuses(): Flow<List<BusEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBus(bus: BusEntity)

    @Query("DELETE FROM buses WHERE id = :id")
    suspend fun deleteBusById(id: Int)
}
