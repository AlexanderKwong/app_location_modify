package com.example.locationchanger.data.repository

import android.content.Context
import com.example.locationchanger.data.local.datastore.SettingsManager
import com.example.locationchanger.domain.repository.AppSettingsRepository
import com.example.locationchanger.utils.MockLocationPermissionChecker
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppSettingsRepositoryImpl @Inject constructor(
    private val settingsManager: SettingsManager,
    private val context: Context
) : AppSettingsRepository {
    
    override fun getDefaultDuration(): Flow<Int> {
        return settingsManager.defaultDuration
    }
    
    override suspend fun setDefaultDuration(duration: Int) {
        settingsManager.setDefaultDuration(duration)
    }
    
    override fun getEnableRandomOffset(): Flow<Boolean> {
        return settingsManager.enableRandomOffset
    }
    
    override suspend fun setEnableRandomOffset(enabled: Boolean) {
        settingsManager.setEnableRandomOffset(enabled)
    }
    
    override fun getRandomOffsetRadius(): Flow<Float> {
        return settingsManager.randomOffsetRadius
    }
    
    override suspend fun setRandomOffsetRadius(radius: Float) {
        settingsManager.setRandomOffsetRadius(radius)
    }
    
    override fun getDefaultAccuracy(): Flow<Float> {
        return settingsManager.defaultAccuracy
    }
    
    override suspend fun setDefaultAccuracy(accuracy: Float) {
        settingsManager.setDefaultAccuracy(accuracy)
    }
    
    override fun getThemeMode(): Flow<String> {
        return settingsManager.themeMode
    }
    
    override suspend fun setThemeMode(mode: String) {
        settingsManager.setThemeMode(mode)
    }
    
    override fun getLastSelectedProvince(): Flow<String?> {
        return settingsManager.lastSelectedProvince
    }
    
    override suspend fun setLastSelectedProvince(province: String) {
        settingsManager.setLastSelectedProvince(province)
    }
    
    override fun getLastSelectedCity(): Flow<String?> {
        return settingsManager.lastSelectedCity
    }
    
    override suspend fun setLastSelectedCity(city: String) {
        settingsManager.setLastSelectedCity(city)
    }
    
    override fun getLastSelectedDistrict(): Flow<String?> {
        return settingsManager.lastSelectedDistrict
    }
    
    override suspend fun setLastSelectedDistrict(district: String) {
        settingsManager.setLastSelectedDistrict(district)
    }
    
    override fun getMockLocationEnabled(): Flow<Boolean> {
        return settingsManager.mockLocationEnabled
    }
    
    override suspend fun setMockLocationEnabled(enabled: Boolean) {
        settingsManager.setMockLocationEnabled(enabled)
    }
    
    override fun isMockLocationPermissionGranted(): Boolean {
        return MockLocationPermissionChecker.isMockLocationEnabled(context)
    }
    
    override suspend fun clearAllSettings() {
        settingsManager.clearAllSettings()
    }
}
