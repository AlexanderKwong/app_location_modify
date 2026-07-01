package com.example.locationchanger.domain.repository

import com.example.locationchanger.domain.model.FavoriteLocation
import kotlinx.coroutines.flow.Flow

interface FavoriteLocationRepository {
    fun getAllFavorites(): Flow<List<FavoriteLocation>>
    
    suspend fun getFavoriteById(id: Long): FavoriteLocation?
    
    suspend fun insertFavorite(favorite: FavoriteLocation): Long
    
    suspend fun updateFavorite(favorite: FavoriteLocation)
    
    suspend fun deleteFavorite(id: Long)
    
    suspend fun deleteAllFavorites()
}
