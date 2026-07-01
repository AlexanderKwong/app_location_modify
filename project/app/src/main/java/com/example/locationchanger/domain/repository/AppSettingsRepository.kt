package com.example.locationchanger.domain.repository

import com.example.locationchanger.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface AppSettingsRepository {
    fun getDefaultDuration(): Flow<Int>
    suspend fun setDefaultDuration(duration: Int)
    
    fun getEnableRandomOffset(): Flow<Boolean>
    suspend fun setEnableRandomOffset(enabled: Boolean)
    
    fun getRandomOffsetRadius(): Flow<Float>
    suspend fun setRandomOffsetRadius(radius: Float)
    
    fun getDefaultAccuracy(): Flow<Float>
    suspend fun setDefaultAccuracy(accuracy: Float)
    
    fun getThemeMode(): Flow<String>
    suspend fun setThemeMode(mode: String)
    
    fun getLastSelectedProvince(): Flow<String?>
    suspend fun setLastSelectedProvince(province: String)
    
    fun getLastSelectedCity(): Flow<String?>
    suspend fun setLastSelectedCity(city: String)
    
    fun getLastSelectedDistrict(): Flow<String?>
    suspend fun setLastSelectedDistrict(district: String)
    
    fun getMockLocationEnabled(): Flow<Boolean>
    suspend fun setMockLocationEnabled(enabled: Boolean)
    
    // 检查Mock Location权限是否开启
    fun isMockLocationPermissionGranted(): Boolean
    
    suspend fun clearAllSettings()
}
