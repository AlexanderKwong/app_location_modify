package com.example.locationchanger.data.repository

import com.example.locationchanger.data.local.database.dao.HistoryDao
import com.example.locationchanger.data.model.mappers.LocationMapper
import com.example.locationchanger.domain.model.LocationHistory
import com.example.locationchanger.domain.repository.LocationHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationHistoryRepositoryImpl @Inject constructor(
    private val historyDao: HistoryDao
) : LocationHistoryRepository {
    
    override fun getAllHistory(): Flow<List<LocationHistory>> {
        return historyDao.getAllHistory()
            .map { entities -> entities.map { LocationMapper.fromEntity(it) } }
    }
    
    override suspend fun getHistoryById(id: Long): LocationHistory? {
        val entity = historyDao.getHistoryById(id)
        return entity?.let { LocationMapper.fromEntity(it) }
    }
    
    override suspend fun insertHistory(history: LocationHistory): Long {
        val entity = LocationMapper.toEntity(history)
        return historyDao.insertHistory(entity)
    }
    
    override suspend fun deleteHistory(id: Long) {
        historyDao.deleteHistory(id)
    }
    
    override suspend fun deleteAllHistory() {
        historyDao.deleteAllHistory()
    }
    
    override fun getRecentHistory(limit: Int): Flow<List<LocationHistory>> {
        return historyDao.getRecentHistory(limit)
            .map { entities -> entities.map { LocationMapper.fromEntity(it) } }
    }
}
