package com.example.locationchanger.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsManager @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        // 偏好设置键
        private val DEFAULT_DURATION = intPreferencesKey("default_duration")
        private val ENABLE_RANDOM_OFFSET = booleanPreferencesKey("enable_random_offset")
        private val RANDOM_OFFSET_RADIUS = floatPreferencesKey("random_offset_radius")
        private val DEFAULT_ACCURACY = floatPreferencesKey("default_accuracy")
        private val THEME_MODE = stringPreferencesKey("theme_mode")
        private val LAST_SELECTED_PROVINCE = stringPreferencesKey("last_selected_province")
        private val LAST_SELECTED_CITY = stringPreferencesKey("last_selected_city")
        private val LAST_SELECTED_DISTRICT = stringPreferencesKey("last_selected_district")
        private val MOCK_LOCATION_ENABLED = booleanPreferencesKey("mock_location_enabled")
    }
    
    // 默认时长（分钟）
    val defaultDuration: Flow<Int> = dataStore.data
        .map { preferences ->
            preferences[DEFAULT_DURATION] ?: 30 // 默认30分钟
        }
    
    suspend fun setDefaultDuration(duration: Int) {
        dataStore.edit {preferences ->
            preferences[DEFAULT_DURATION] = duration
        }
    }
    
    // 是否启用随机偏移
    val enableRandomOffset: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[ENABLE_RANDOM_OFFSET] ?: false
        }
    
    suspend fun setEnableRandomOffset(enabled: Boolean) {
        dataStore.edit {preferences ->
            preferences[ENABLE_RANDOM_OFFSET] = enabled
        }
    }
    
    // 随机偏移半径（米）
    val randomOffsetRadius: Flow<Float> = dataStore.data
        .map { preferences ->
            preferences[RANDOM_OFFSET_RADIUS] ?: 100f // 默认100米
        }
    
    suspend fun setRandomOffsetRadius(radius: Float) {
        dataStore.edit {preferences ->
            preferences[RANDOM_OFFSET_RADIUS] = radius
        }
    }
    
    // 默认精度（米）
    val defaultAccuracy: Flow<Float> = dataStore.data
        .map { preferences ->
            preferences[DEFAULT_ACCURACY] ?: 1f // 默认1米
        }
    
    suspend fun setDefaultAccuracy(accuracy: Float) {
        dataStore.edit {preferences ->
            preferences[DEFAULT_ACCURACY] = accuracy
        }
    }
    
    // 主题模式
    val themeMode: Flow<String> = dataStore.data
        .map { preferences ->
            preferences[THEME_MODE] ?: "system" // 默认系统主题
        }
    
    suspend fun setThemeMode(mode: String) {
        dataStore.edit {preferences ->
            preferences[THEME_MODE] = mode
        }
    }
    
    // 上次选择的省份
    val lastSelectedProvince: Flow<String?> = dataStore.data
        .map { preferences ->
            preferences[LAST_SELECTED_PROVINCE]
        }
    
    suspend fun setLastSelectedProvince(province: String) {
        dataStore.edit {preferences ->
            preferences[LAST_SELECTED_PROVINCE] = province
        }
    }
    
    // 上次选择的城市
    val lastSelectedCity: Flow<String?> = dataStore.data
        .map { preferences ->
            preferences[LAST_SELECTED_CITY]
        }
    
    suspend fun setLastSelectedCity(city: String) {
        dataStore.edit {preferences ->
            preferences[LAST_SELECTED_CITY] = city
        }
    }
    
    // 上次选择的区县
    val lastSelectedDistrict: Flow<String?> = dataStore.data
        .map { preferences ->
            preferences[LAST_SELECTED_DISTRICT]
        }
    
    suspend fun setLastSelectedDistrict(district: String) {
        dataStore.edit {preferences ->
            preferences[LAST_SELECTED_DISTRICT] = district
        }
    }
    
    // 位置模拟是否启用
    val mockLocationEnabled: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[MOCK_LOCATION_ENABLED] ?: false
        }
    
    suspend fun setMockLocationEnabled(enabled: Boolean) {
        dataStore.edit {preferences ->
            preferences[MOCK_LOCATION_ENABLED] = enabled
        }
    }
    
    // 清除所有设置
    suspend fun clearAllSettings() {
        dataStore.edit {it.clear() }
    }
}
