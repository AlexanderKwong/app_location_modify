package com.example.locationchanger.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.locationchanger.data.local.database.dao.FavoriteDao
import com.example.locationchanger.data.local.database.dao.HistoryDao
import com.example.locationchanger.data.local.database.dao.LocationDao
import com.example.locationchanger.data.local.database.entity.FavoriteEntity
import com.example.locationchanger.data.local.database.entity.HistoryEntity
import com.example.locationchanger.data.local.database.entity.LocationEntity

@Database(
    entities = [
        LocationEntity::class,
        HistoryEntity::class,
        FavoriteEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun locationDao(): LocationDao
    abstract fun historyDao(): HistoryDao
    abstract fun favoriteDao(): FavoriteDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "location_changer.db"
                ).fallbackToDestructiveMigration()
                .build().also {
                    INSTANCE = it
                }
            }
        }
    }
}
