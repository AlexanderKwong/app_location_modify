package com.example.locationchanger.data.local.database.dao

import com.example.locationchanger.data.local.database.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface FavoriteDao {
    @Insert
    suspend fun insertFavorite(favorite: FavoriteEntity): Long
    
    @Query("SELECT * FROM favorites ORDER BY name")
    fun getAllFavorites(): Flow<List<FavoriteEntity>>
    
    @Query("SELECT * FROM favorites WHERE id = :id")
    suspend fun getFavoriteById(id: Long): FavoriteEntity?
    
    @Update
    suspend fun updateFavorite(favorite: FavoriteEntity)
    
    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteFavorite(id: Long)
    
    @Query("DELETE FROM favorites")
    suspend fun deleteAllFavorites()
}
