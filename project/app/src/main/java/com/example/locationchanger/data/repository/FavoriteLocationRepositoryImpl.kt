package com.example.locationchanger.data.repository

import com.example.locationchanger.data.local.database.dao.FavoriteDao
import com.example.locationchanger.data.model.mappers.FavoriteMapper
import com.example.locationchanger.domain.model.FavoriteLocation
import com.example.locationchanger.domain.repository.FavoriteLocationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoriteLocationRepositoryImpl @Inject constructor(
    private val favoriteDao: FavoriteDao
) : FavoriteLocationRepository {
    
    override fun getAllFavorites(): Flow<List<FavoriteLocation>> {
        return favoriteDao.getAllFavorites()
            .map { entities -> entities.map { FavoriteMapper.fromEntity(it) } }
    }
    
    override suspend fun getFavoriteById(id: Long): FavoriteLocation? {
        val entity = favoriteDao.getFavoriteById(id)
        return entity?.let { FavoriteMapper.fromEntity(it) }
    }
    
    override suspend fun insertFavorite(favorite: FavoriteLocation): Long {
        val entity = FavoriteMapper.toEntity(favorite)
        return favoriteDao.insertFavorite(entity)
    }
    
    override suspend fun updateFavorite(favorite: FavoriteLocation) {
        val entity = FavoriteMapper.toEntity(favorite)
        favoriteDao.updateFavorite(entity)
    }
    
    override suspend fun deleteFavorite(id: Long) {
        favoriteDao.deleteFavorite(id)
    }
    
    override suspend fun deleteAllFavorites() {
        favoriteDao.deleteAllFavorites()
    }
}
