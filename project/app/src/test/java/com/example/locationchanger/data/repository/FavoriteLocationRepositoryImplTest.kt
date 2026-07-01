package com.example.locationchanger.data.repository

import com.example.locationchanger.data.local.database.dao.FavoriteDao
import com.example.locationchanger.data.local.database.entity.FavoriteEntity
import com.example.locationchanger.data.model.mappers.FavoriteMapper
import com.example.locationchanger.domain.model.FavoriteLocation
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

class FavoriteLocationRepositoryImplTest {
    
    @Mock
    private lateinit var favoriteDao: FavoriteDao
    
    private lateinit var repository: FavoriteLocationRepositoryImpl
    
    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        repository = FavoriteLocationRepositoryImpl(favoriteDao)
    }
    
    @Test
    fun `getAllFavorites should return empty list when dao returns empty`() = runTest {
        whenever(favoriteDao.getAllFavorites()).thenReturn(kotlinx.coroutines.flow.flowOf(emptyList()))
        
        val result = repository.getAllFavorites().first()
        
        assertThat(result).isEmpty()
    }
    
    @Test
    fun `getAllFavorites should return mapped list when dao has data`() = runTest {
        val entities = listOf(
            FavoriteEntity(1, 39.9042, 116.4074, "北京市", "天安门", "备注"),
            FavoriteEntity(2, 31.2304, 121.4737, "上海市", "外滩", null)
        )
        whenever(favoriteDao.getAllFavorites()).thenReturn(kotlinx.coroutines.flow.flowOf(entities))
        
        val result = repository.getAllFavorites().first()
        
        assertThat(result).hasSize(2)
        assertThat(result[0].address).isEqualTo("北京市")
        assertThat(result[1].address).isEqualTo("上海市")
    }
    
    @Test
    fun `getFavoriteById should return null when not found`() = runTest {
        whenever(favoriteDao.getFavoriteById(1)).thenReturn(null)
        
        val result = repository.getFavoriteById(1)
        
        assertThat(result).isNull()
    }
    
    @Test
    fun `getFavoriteById should return mapped entity when found`() = runTest {
        val entity = FavoriteEntity(1, 39.9042, 116.4074, "北京市", "天安门", "备注")
        whenever(favoriteDao.getFavoriteById(1)).thenReturn(entity)
        
        val result = repository.getFavoriteById(1)
        
        assertThat(result).isNotNull()
        assertThat(result!!.address).isEqualTo("北京市")
        assertThat(result!!.note).isEqualTo("备注")
    }
    
    @Test
    fun `insertFavorite should return id when successful`() = runTest {
        val favorite = FavoriteLocation(0, 39.9042, 116.4074, "北京市", "天安门", "备注")
        whenever(favoriteDao.insertFavorite(any())).thenReturn(1L)
        
        val result = repository.insertFavorite(favorite)
        
        assertThat(result).isEqualTo(1L)
        verify(favoriteDao).insertFavorite(any())
    }
    
    @Test
    fun `updateFavorite should call dao update`() = runTest {
        val favorite = FavoriteLocation(1, 39.9042, 116.4074, "北京市", "天安门", "更新备注")
        
        repository.updateFavorite(favorite)
        
        verify(favoriteDao).updateFavorite(any())
    }
    
    @Test
    fun `deleteFavorite should call dao delete`() = runTest {
        repository.deleteFavorite(1)
        
        verify(favoriteDao).deleteFavorite(1)
    }
    
    @Test
    fun `deleteAllFavorites should call dao deleteAll`() = runTest {
        repository.deleteAllFavorites()
        
        verify(favoriteDao).deleteAllFavorites()
    }
}
