package com.example.locationchanger.utils

import android.content.Context
import android.os.Build
import android.provider.Settings
import android.util.Log

object MockLocationPermissionChecker {
    private const val TAG = "MockLocationPermission"
    
    /**
     * 检查Mock Location权限是否开启
     * @param context 上下文
     * @return true 如果权限已开启，false 否则
     */
    fun isMockLocationEnabled(context: Context): Boolean {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                // Android 6.0及以上，检查应用是否被设置为模拟位置应用
                val mockLocationApp = Settings.Secure.getString(
                    context.contentResolver,
                    "mock_location_app"
                )
                Log.d(TAG, "Mock location app: $mockLocationApp, package name: ${context.packageName}")
                return mockLocationApp == context.packageName
            } else {
                // Android 6.0以下，检查应用是否在模拟位置应用列表中
                return Settings.Secure.getString(
                    context.contentResolver,
                    Settings.Secure.ALLOW_MOCK_LOCATION
                ) == context.packageName
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking mock location permission: ${e.message}")
            return false
        }
    }
    
    /**
     * 检查是否可以模拟位置
     * @param context 上下文
     * @return true 如果可以模拟位置，false 否则
     */
    fun canMockLocation(context: Context): Boolean {
        // 检查模拟位置权限是否开启
        val isMockLocationEnabled = isMockLocationEnabled(context)
        Log.d(TAG, "Mock location enabled: $isMockLocationEnabled")
        return isMockLocationEnabled
    }
    
    /**
     * 获取开发者选项设置页面的Intent
     * @return 设置页面Intent的Action
     */
    fun getDeveloperOptionsIntentAction(): String {
        return Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS
    }
    
    /**
     * 获取应用模拟位置设置页面的Intent
     * @param packageName 应用包名
     * @return 设置页面Intent的Action
     */
    fun getAppMockLocationIntentAction(packageName: String): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // Android 6.0及以上，跳转到应用的模拟位置设置页面
            "android.settings.APPLICATION_DEVELOPMENT_SETTINGS"
        } else {
            // Android 6.0以下，跳转到开发者选项页面
            Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS
        }
    }
}
