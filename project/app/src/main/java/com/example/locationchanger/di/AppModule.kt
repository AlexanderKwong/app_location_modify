package com.example.locationchanger.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.example.locationchanger.data.cache.CacheManager
import com.example.locationchanger.data.local.database.AppDatabase
import com.example.locationchanger.data.local.datastore.SettingsManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Singleton

private const val APP_SETTINGS = "app_settings"

private val Context.dataStore by preferencesDataStore(name = APP_SETTINGS)

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Singleton
    @Provides
    fun provideDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> {
        return context.dataStore
    }
    
    @Singleton
    @Provides
    fun provideApplicationContext(
        @ApplicationContext context: Context
    ): Context {
        return context
    }
    
    @Singleton
    @Provides
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return AppDatabase.getInstance(context)
    }
    
    @Singleton
    @Provides
    fun provideSettingsManager(
        dataStore: DataStore<Preferences>
    ): SettingsManager {
        return SettingsManager(dataStore)
    }
    
    @Singleton
    @Provides
    fun provideJson(): Json {
        return Json {
            ignoreUnknownKeys = true
            isLenient = true
            encodeDefaults = true
        }
    }
    
    @Singleton
    @Provides
    fun provideCacheManager(
        @ApplicationContext context: Context,
        json: Json
    ): CacheManager {
        return CacheManager(context, json)
    }
}
