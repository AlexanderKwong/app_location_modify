package com.example.locationchanger.ui.screen.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import com.example.locationchanger.service.MockLocationService
import com.example.locationchanger.service.ResetLocationWorker
import com.example.locationchanger.domain.model.Province
import com.example.locationchanger.domain.repository.AdministrativeRegionRepository
import com.example.locationchanger.domain.repository.AppSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val administrativeRegionRepository: AdministrativeRegionRepository,
    private val appSettingsRepository: AppSettingsRepository,
    private val context: Context,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    // 从SavedStateHandle恢复关键状态信息
    private val _uiState = MutableStateFlow(
        MainUiState(
            selectedProvince = savedStateHandle.get("selectedProvince"),
            selectedCity = savedStateHandle.get("selectedCity"),
            selectedDistrict = savedStateHandle.get("selectedDistrict"),
            selectedLatitude = savedStateHandle.get("selectedLatitude"),
            selectedLongitude = savedStateHandle.get("selectedLongitude"),
            selectedAddress = savedStateHandle.get("selectedAddress") ?: "",
            selectedDuration = DurationOption.values().find { it.name == savedStateHandle.get("selectedDuration") } ?: DurationOption.THIRTY_MINUTES,
            customDuration = savedStateHandle.get("customDuration") ?: 30,
            isSimulating = savedStateHandle.get("isSimulating") ?: false,
            currentStatus = savedStateHandle.get("currentStatus") ?: "真实位置",
            currentLatitude = savedStateHandle.get("currentLatitude"),
            currentLongitude = savedStateHandle.get("currentLongitude"),
            remainingTime = savedStateHandle.get("remainingTime") ?: 0,
            totalTime = savedStateHandle.get("totalTime") ?: 0
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()
    
    init {
        // 监听uiState的变化，保存关键状态到SavedStateHandle
        viewModelScope.launch {
            uiState.collect {
                savedStateHandle["selectedProvince"] = it.selectedProvince
                savedStateHandle["selectedCity"] = it.selectedCity
                savedStateHandle["selectedDistrict"] = it.selectedDistrict
                savedStateHandle["selectedLatitude"] = it.selectedLatitude
                savedStateHandle["selectedLongitude"] = it.selectedLongitude
                savedStateHandle["selectedAddress"] = it.selectedAddress
                savedStateHandle["selectedDuration"] = it.selectedDuration.name
                savedStateHandle["customDuration"] = it.customDuration
                savedStateHandle["isSimulating"] = it.isSimulating
                savedStateHandle["currentStatus"] = it.currentStatus
                savedStateHandle["currentLatitude"] = it.currentLatitude
                savedStateHandle["currentLongitude"] = it.currentLongitude
                savedStateHandle["remainingTime"] = it.remainingTime
                savedStateHandle["totalTime"] = it.totalTime
            }
        }
    }
    
    private val handler = Handler(Looper.getMainLooper())
    private var autoStopRunnable: Runnable? = null
    private lateinit var workManager: WorkManager
    
    private lateinit var locationManager: LocationManager
    private lateinit var locationListener: LocationListener
    
    init {
        workManager = WorkManager.getInstance(context)
        loadAdministrativeRegions()
        startLocationUpdates()
    }
    
    private fun startLocationUpdates() {
        locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        
        locationListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                // 只有在非模拟状态下才更新真实位置
                if (!_uiState.value.isSimulating) {
                    _uiState.value = _uiState.value.copy(
                        currentLatitude = location.latitude,
                        currentLongitude = location.longitude
                    )
                    Log.d("MainViewModel", "Location updated: ${location.latitude}, ${location.longitude}")
                }
            }
            
            override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }
        
        // 尝试从GPS提供者获取位置
        try {
            locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                1000L, // 1秒更新一次
                0f, // 位置变化0米时更新
                locationListener
            )
        } catch (e: SecurityException) {
            Log.e("MainViewModel", "No GPS permission: ${e.message}")
        }
        
        // 尝试从网络提供者获取位置
        try {
            locationManager.requestLocationUpdates(
                LocationManager.NETWORK_PROVIDER,
                1000L, // 1秒更新一次
                0f, // 位置变化0米时更新
                locationListener
            )
        } catch (e: SecurityException) {
            Log.e("MainViewModel", "No network location permission: ${e.message}")
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        // 停止位置更新
        try {
            locationManager.removeUpdates(locationListener)
        } catch (e: Exception) {
            Log.e("MainViewModel", "Error removing location updates: ${e.message}")
        }
    }
    
    private fun loadAdministrativeRegions() {
        viewModelScope.launch {
            try {
                val regions = administrativeRegionRepository.getAllProvinces()
                _uiState.value = _uiState.value.copy(
                    provinces = regions,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
    
    fun selectProvince(provinceName: String) {
        viewModelScope.launch {
            val cities = administrativeRegionRepository.getCitiesByProvince(provinceName)
            _uiState.value = _uiState.value.copy(
                selectedProvince = provinceName,
                selectedCity = null,
                selectedDistrict = null,
                cities = cities
            )
        }
    }
    
    fun selectCity(cityName: String) {
        viewModelScope.launch {
            val districts = administrativeRegionRepository.getDistrictsByCity(
                _uiState.value.selectedProvince ?: "",
                cityName
            )
            _uiState.value = _uiState.value.copy(
                selectedCity = cityName,
                selectedDistrict = null,
                districts = districts
            )
        }
    }
    
    fun selectDistrict(districtName: String) {
        _uiState.value = _uiState.value.copy(
            selectedDistrict = districtName
        )
    }
    
    fun showProvinceDialog() {
        _uiState.value = _uiState.value.copy(
            showProvinceDialog = true,
            showCityDialog = false,
            showDistrictDialog = false
        )
    }
    
    fun showCityDialog() {
        _uiState.value = _uiState.value.copy(
            showProvinceDialog = false,
            showCityDialog = true,
            showDistrictDialog = false
        )
    }
    
    fun showDistrictDialog() {
        _uiState.value = _uiState.value.copy(
            showProvinceDialog = false,
            showCityDialog = false,
            showDistrictDialog = true
        )
    }
    
    fun hideAllDialogs() {
        _uiState.value = _uiState.value.copy(
            showProvinceDialog = false,
            showCityDialog = false,
            showDistrictDialog = false
        )
    }
    
    fun selectLocation(latitude: Double, longitude: Double, address: String) {
        _uiState.value = _uiState.value.copy(
            selectedLatitude = latitude,
            selectedLongitude = longitude,
            selectedAddress = address
        )
    }
    
    fun selectDuration(duration: DurationOption) {
        _uiState.value = _uiState.value.copy(
            selectedDuration = duration
        )
    }
    
    fun setCustomDuration(minutes: Int) {
        _uiState.value = _uiState.value.copy(
            customDuration = minutes,
            selectedDuration = DurationOption.CUSTOM
        )
    }
    
    fun confirmLocationChange() {
        val latitude = _uiState.value.selectedLatitude
        val longitude = _uiState.value.selectedLongitude
        val address = _uiState.value.selectedAddress
        
        if (latitude != null && longitude != null) {
            startMockLocationService(latitude, longitude, address)
            _uiState.value = _uiState.value.copy(
                isSimulating = true,
                currentStatus = "模拟位置",
                currentLatitude = latitude,
                currentLongitude = longitude
            )
            
            // 启动自动停止定时器
            startAutoStopTimer()
        }
    }
    
    private var countdownRunnable: Runnable? = null
    
    private fun startAutoStopTimer() {
        // 取消之前的定时器
        cancelAutoStopTimer()
        
        val selectedDuration = _uiState.value.selectedDuration
        val customDuration = _uiState.value.customDuration
        
        val durationInMinutes = when (selectedDuration) {
            DurationOption.FIFTEEN_MINUTES -> 15
            DurationOption.THIRTY_MINUTES -> 30
            DurationOption.ONE_HOUR -> 60
            DurationOption.TWO_HOURS -> 120
            DurationOption.CUSTOM -> customDuration
            DurationOption.PERMANENT -> -1 // 永久，不自动停止
        }
        
        if (durationInMinutes > 0) {
            val totalSeconds = durationInMinutes * 60
            var remainingSeconds = totalSeconds
            
            // 更新UI状态，设置总时间和剩余时间
            _uiState.value = _uiState.value.copy(
                totalTime = totalSeconds,
                remainingTime = remainingSeconds
            )
            
            // 启动倒计时
            countdownRunnable = object : Runnable {
                override fun run() {
                    remainingSeconds--
                    
                    // 更新UI状态
                    _uiState.value = _uiState.value.copy(
                        remainingTime = remainingSeconds
                    )
                    
                    if (remainingSeconds > 0) {
                        // 继续倒计时
                        handler.postDelayed(this, 1000L)
                    } else {
                        // 倒计时结束，恢复真实位置
                        restoreRealLocation()
                    }
                }
            }
            
            // 启动倒计时
            handler.postDelayed(countdownRunnable!!, 1000L)
            
            // 使用WorkManager调度自动停止任务
            val workRequest = OneTimeWorkRequestBuilder<ResetLocationWorker>()
                .setInitialDelay(durationInMinutes.toLong(), TimeUnit.MINUTES)
                .addTag(ResetLocationWorker.WORK_NAME)
                .build()
            
            workManager.enqueue(workRequest)
        }
    }
    
    private fun cancelAutoStopTimer() {
        autoStopRunnable?.let {
            handler.removeCallbacks(it)
        }
        autoStopRunnable = null
        
        // 取消倒计时
        countdownRunnable?.let {
            handler.removeCallbacks(it)
        }
        countdownRunnable = null
        
        // 取消WorkManager中的任务
        workManager.cancelAllWorkByTag(ResetLocationWorker.WORK_NAME)
    }
    
    fun restoreRealLocation() {
        stopMockLocationService()
        _uiState.value = _uiState.value.copy(
            isSimulating = false,
            currentStatus = "真实位置",
            remainingTime = 0,
            totalTime = 0
        )
        
        // 取消自动停止定时器
        cancelAutoStopTimer()
    }
    
    private fun startMockLocationService(latitude: Double, longitude: Double, address: String) {
        val intent = Intent(context, MockLocationService::class.java)
        intent.action = MockLocationService.ACTION_START
        intent.putExtra(MockLocationService.EXTRA_LATITUDE, latitude)
        intent.putExtra(MockLocationService.EXTRA_LONGITUDE, longitude)
        intent.putExtra(MockLocationService.EXTRA_ADDRESS, address)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }
    
    private fun stopMockLocationService() {
        val intent = Intent(context, MockLocationService::class.java)
        intent.action = MockLocationService.ACTION_STOP
        context.startService(intent)
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    fun isMockLocationPermissionGranted(): Boolean {
        return appSettingsRepository.isMockLocationPermissionGranted()
    }
    
    fun goToDeveloperSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}

data class MainUiState(
    val isLoading: Boolean = true,
    val provinces: List<Province> = emptyList(),
    val cities: List<String> = emptyList(),
    val districts: List<String> = emptyList(),
    val selectedProvince: String? = null,
    val selectedCity: String? = null,
    val selectedDistrict: String? = null,
    val selectedLatitude: Double? = null,
    val selectedLongitude: Double? = null,
    val selectedAddress: String = "",
    val selectedDuration: DurationOption = DurationOption.THIRTY_MINUTES,
    val customDuration: Int = 30,
    val isSimulating: Boolean = false,
    val currentStatus: String = "真实位置",
    val currentLatitude: Double? = null,
    val currentLongitude: Double? = null,
    val showProvinceDialog: Boolean = false,
    val showCityDialog: Boolean = false,
    val showDistrictDialog: Boolean = false,
    val error: String? = null,
    val remainingTime: Int = 0, // 剩余时间（秒）
    val totalTime: Int = 0 // 总时间（秒）
)

enum class DurationOption(val displayName: String, val minutes: Int) {
    FIFTEEN_MINUTES("15分钟", 15),
    THIRTY_MINUTES("30分钟", 30),
    ONE_HOUR("1小时", 60),
    TWO_HOURS("2小时", 120),
    PERMANENT("永久", -1),
    CUSTOM("自定义", 0)
}