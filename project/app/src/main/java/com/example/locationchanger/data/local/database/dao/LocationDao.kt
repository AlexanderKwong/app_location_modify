package com.example.locationchanger.data.local.database.dao

import com.example.locationchanger.data.local.database.entity.LocationEntity
import kotlinx.coroutines.flow.Flow
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface LocationDao {
    @Insert
    suspend fun insertLocation(location: LocationEntity): Long
    
    @Query("SELECT * FROM locations ORDER BY timestamp DESC")
    fun getAllLocations(): Flow<List<LocationEntity>>
    
    @Query("SELECT * FROM locations WHERE id = :id")
    suspend fun getLocationById(id: Long): LocationEntity?
    
    @Query("DELETE FROM locations WHERE id = :id")
    suspend fun deleteLocation(id: Long)
    
    @Query("DELETE FROM locations")
    suspend fun deleteAllLocations()
}
