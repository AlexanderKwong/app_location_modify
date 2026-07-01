package com.example.locationchanger.domain.repository

import com.example.locationchanger.domain.model.LocationHistory
import kotlinx.coroutines.flow.Flow

interface LocationHistoryRepository {
    fun getAllHistory(): Flow<List<LocationHistory>>
    
    suspend fun getHistoryById(id: Long): LocationHistory?
    
    suspend fun insertHistory(history: LocationHistory): Long
    
    suspend fun deleteHistory(id: Long)
    
    suspend fun deleteAllHistory()
    
    fun getRecentHistory(limit: Int): Flow<List<LocationHistory>>
}
