package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "buses")
data class BusEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val color: Long,
    val windowType: String,
    val wheelType: String,
    val timestamp: Long = System.currentTimeMillis()
)
