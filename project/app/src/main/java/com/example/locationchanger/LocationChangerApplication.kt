package com.example.locationchanger

import android.app.Application
import com.baidu.mapapi.CoordType
import com.baidu.mapapi.SDKInitializer
import dagger.hilt.android.HiltAndroidApp
import java.lang.Thread

@HiltAndroidApp
class LocationChangerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        try {
            // 初始化百度地图SDK
            SDKInitializer.initialize(this)
            // 设置坐标类型为GCJ02
            SDKInitializer.setCoordType(CoordType.GCJ02)
        } catch (e: Exception) {
            // 捕获初始化异常，避免应用崩溃
            e.printStackTrace()
        }
    }
}