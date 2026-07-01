package com.example.locationchanger.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.locationchanger.MainActivity
import com.example.locationchanger.R

class MockLocationService : Service() {
    private val TAG = "MockLocationService"
    private val NOTIFICATION_CHANNEL_ID = "mock_location_channel"
    private val NOTIFICATION_ID = 1
    private val UPDATE_INTERVAL = 1000L // 1秒更新一次
    
    companion object {
        const val ACTION_START = "com.example.locationchanger.ACTION_START"
        const val ACTION_STOP = "com.example.locationchanger.ACTION_STOP"
        const val EXTRA_LATITUDE = "com.example.locationchanger.EXTRA_LATITUDE"
        const val EXTRA_LONGITUDE = "com.example.locationchanger.EXTRA_LONGITUDE"
        const val EXTRA_ADDRESS = "com.example.locationchanger.EXTRA_ADDRESS"
    }
    
    private var currentLatitude: Double? = null
    private var currentLongitude: Double? = null
    private var currentAddress: String? = null
    private val handler = Handler(Looper.getMainLooper())
    private var updateRunnable: Runnable? = null
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val latitude = intent.getDoubleExtra(EXTRA_LATITUDE, 0.0)
                val longitude = intent.getDoubleExtra(EXTRA_LONGITUDE, 0.0)
                val address = intent.getStringExtra(EXTRA_ADDRESS) ?: ""
                
                currentLatitude = latitude
                currentLongitude = longitude
                currentAddress = address
                
                startForeground(NOTIFICATION_ID, createNotification())
                startLocationUpdateTimer()
            }
            ACTION_STOP -> {
                stopLocationUpdateTimer()
                stopMocking()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_STICKY
    }
    
    private fun startLocationUpdateTimer() {
        // 取消之前的定时器
        stopLocationUpdateTimer()
        
        updateRunnable = object : Runnable {
            override fun run() {
                currentLatitude?.let { lat ->
                    currentLongitude?.let { lon ->
                        mockLocation(lat, lon)
                    }
                }
                // 继续执行定时器
                handler.postDelayed(this, UPDATE_INTERVAL)
            }
        }
        
        // 启动定时器
        handler.post(updateRunnable!!)
    }
    
    private fun stopLocationUpdateTimer() {
        updateRunnable?.let {
            handler.removeCallbacks(it)
        }
        updateRunnable = null
    }
    
    private fun createNotification(): Notification {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "位置模拟服务",
                NotificationManager.IMPORTANCE_LOW
            )
            channel.description = "显示位置模拟状态和控制"
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
        
        // 点击通知跳转到主界面
        val mainIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val mainPendingIntent = PendingIntent.getActivity(
            this,
            0,
            mainIntent,
            PendingIntent.FLAG_IMMUTABLE
        )
        
        // 停止模拟的Intent
        val stopIntent = Intent(this, MockLocationService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_IMMUTABLE
        )
        
        val contentText = if (currentAddress.isNullOrEmpty()) {
            "正在模拟位置: ${currentLatitude}, ${currentLongitude}"
        } else {
            "正在模拟位置: ${currentAddress}"
        }
        
        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("位置修改助手 - 模拟中")
            .setContentText(contentText)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentIntent(mainPendingIntent)
            .setAutoCancel(false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "停止模拟",
                stopPendingIntent
            )
            .build()
    }
    
    // 更新通知内容
    fun updateNotification() {
        val notification = createNotification()
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
    
    private fun mockLocation(latitude: Double, longitude: Double) {
        try {
            val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val providers = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER
            )
            
            Log.d(TAG, "Mocking location: $latitude, $longitude")
            
            providers.forEach { provider ->
                try {
                    Log.d(TAG, "Processing provider: $provider")
                    
                    // 无论提供者是否启用，都添加测试提供者
                    try {
                        // 尝试移除已存在的测试提供者
                        try {
                            locationManager.removeTestProvider(provider)
                            Log.d(TAG, "Removed existing test provider: $provider")
                        } catch (e: Exception) {
                            // 忽略移除失败的情况
                            Log.d(TAG, "No existing test provider to remove: $provider")
                        }
                        
                        // 添加测试提供者
                        locationManager.addTestProvider(
                            provider,
                            false, false, false, false, true, true, true,
                            android.location.Criteria.POWER_LOW,
                            android.location.Criteria.ACCURACY_FINE
                        )
                        Log.d(TAG, "Added test provider: $provider")
                    } catch (e: Exception) {
                        Log.e(TAG, "Error adding test provider: ${e.message}")
                    }
                    
                    // 启用测试提供者
                    locationManager.setTestProviderEnabled(provider, true)
                    Log.d(TAG, "Enabled test provider: $provider")
                    
                    // 创建位置对象
                    val location = Location(provider).apply {
                        this.latitude = latitude
                        this.longitude = longitude
                        this.altitude = 0.0
                        this.accuracy = 1.0f
                        this.speed = 0.0f
                        this.bearing = 0.0f
                        this.time = System.currentTimeMillis()
                        this.elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos()
                    }
                    
                    // 设置测试提供者位置
                    locationManager.setTestProviderLocation(provider, location)
                    Log.d(TAG, "Set test provider location: $latitude, $longitude via $provider")
                    
                } catch (e: SecurityException) {
                    Log.e(TAG, "Security exception for $provider: ${e.message}")
                } catch (e: Exception) {
                    Log.e(TAG, "Error mocking location for $provider: ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in mockLocation: ${e.message}")
        }
    }
    
    private fun stopMocking() {
        try {
            val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val providers = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER
            )
            
            providers.forEach { provider ->
                try {
                    locationManager.removeTestProvider(provider)
                    Log.d(TAG, "Removed test provider: $provider")
                } catch (e: Exception) {
                    // 忽略异常，可能是提供者不存在
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in stopMocking: ${e.message}")
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        stopMocking()
    }
}