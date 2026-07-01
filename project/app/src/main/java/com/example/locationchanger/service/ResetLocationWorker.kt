package com.example.locationchanger.service

import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.locationchanger.MainActivity

class ResetLocationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    companion object {
        const val WORK_NAME = "ResetLocationWorker"
    }
    
    override suspend fun doWork(): Result {
        try {
            // 发送广播或启动服务来恢复真实位置
            val intent = Intent(applicationContext, MockLocationService::class.java)
            intent.action = MockLocationService.ACTION_STOP
            applicationContext.startService(intent)
            
            // 也可以发送广播给MainActivity，通知它更新UI
            val broadcastIntent = Intent("com.example.locationchanger.ACTION_RESET_LOCATION")
            broadcastIntent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES)
            broadcastIntent.setPackage(applicationContext.packageName) // 设置包名，使用显式Intent
            applicationContext.sendBroadcast(broadcastIntent)
            
            return Result.success()
        } catch (e: Exception) {
            return Result.failure()
        }
    }
}
