package com.example.data

import kotlinx.coroutines.flow.Flow

class BusRepository(private val busDao: BusDao) {
    val allBuses: Flow<List<BusEntity>> = busDao.getAllBuses()

    suspend fun insert(bus: BusEntity) = busDao.insertBus(bus)

    suspend fun deleteById(id: Int) = busDao.deleteBusById(id)
}
