package com.example.locationchanger.data.repository

import com.example.locationchanger.data.local.database.dao.HistoryDao
import com.example.locationchanger.data.local.database.entity.HistoryEntity
import com.example.locationchanger.data.model.mappers.LocationMapper
import com.example.locationchanger.domain.model.LocationHistory
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.LocalDateTime

class LocationHistoryRepositoryImplTest {
    
    @Mock
    private lateinit var historyDao: HistoryDao
    
    private lateinit var repository: LocationHistoryRepositoryImpl
    
    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        repository = LocationHistoryRepositoryImpl(historyDao)
    }
    
    @Test
    fun `getAllHistory should return empty list when dao returns empty`() = runTest {
        whenever(historyDao.getAllHistory()).thenReturn(kotlinx.coroutines.flow.flowOf(emptyList()))
        
        val result = repository.getAllHistory().first()
        
        assertThat(result).isEmpty()
    }
    
    @Test
    fun `getAllHistory should return mapped list when dao has data`() = runTest {
        val entities = listOf(
            HistoryEntity(1, 1, 39.9042, 116.4074, "北京市", "天安门", LocalDateTime.now()),
            HistoryEntity(2, 2, 31.2304, 121.4737, "上海市", "外滩", LocalDateTime.now())
        )
        whenever(historyDao.getAllHistory()).thenReturn(kotlinx.coroutines.flow.flowOf(entities))
        
        val result = repository.getAllHistory().first()
        
        assertThat(result).hasSize(2)
        assertThat(result[0].address).isEqualTo("北京市")
        assertThat(result[1].address).isEqualTo("上海市")
    }
    
    @Test
    fun `getHistoryById should return null when not found`() = runTest {
        whenever(historyDao.getHistoryById(1)).thenReturn(null)
        
        val result = repository.getHistoryById(1)
        
        assertThat(result).isNull()
    }
    
    @Test
    fun `getHistoryById should return mapped entity when found`() = runTest {
        val entity = HistoryEntity(1, 1, 39.9042, 116.4074, "北京市", "天安门", LocalDateTime.now())
        whenever(historyDao.getHistoryById(1)).thenReturn(entity)
        
        val result = repository.getHistoryById(1)
        
        assertThat(result).isNotNull()
        assertThat(result!!.address).isEqualTo("北京市")
    }
    
    @Test
    fun `insertHistory should return id when successful`() = runTest {
        val history = LocationHistory(0, 1, 39.9042, 116.4074, "北京市", "天安门")
        whenever(historyDao.insertHistory(any())).thenReturn(1L)
        
        val result = repository.insertHistory(history)
        
        assertThat(result).isEqualTo(1L)
        verify(historyDao).insertHistory(any())
    }
    
    @Test
    fun `deleteHistory should call dao delete`() = runTest {
        repository.deleteHistory(1)
        
        verify(historyDao).deleteHistory(1)
    }
    
    @Test
    fun `deleteAllHistory should call dao deleteAll`() = runTest {
        repository.deleteAllHistory()
        
        verify(historyDao).deleteAllHistory()
    }
    
    @Test
    fun `getRecentHistory should return empty when dao returns empty`() = runTest {
        whenever(historyDao.getRecentHistory(10)).thenReturn(kotlinx.coroutines.flow.flowOf(emptyList()))
        
        val result = repository.getRecentHistory(10).first()
        
        assertThat(result).isEmpty()
    }
    
    @Test
    fun `getRecentHistory should return limited list`() = runTest {
        val entities = listOf(
            HistoryEntity(1, 1, 39.9042, 116.4074, "北京市", "天安门", LocalDateTime.now()),
            HistoryEntity(2, 2, 31.2304, 121.4737, "上海市", "外滩", LocalDateTime.now())
        )
        whenever(historyDao.getRecentHistory(10)).thenReturn(kotlinx.coroutines.flow.flowOf(entities))
        
        val result = repository.getRecentHistory(10).first()
        
        assertThat(result).hasSize(2)
        assertThat(result[0].address).isEqualTo("北京市")
    }
}
