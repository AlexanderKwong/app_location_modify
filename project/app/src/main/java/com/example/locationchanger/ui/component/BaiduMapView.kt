package com.example.locationchanger.ui.component

import android.content.Context
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.baidu.mapapi.map.BaiduMap
import com.baidu.mapapi.map.MapView
import com.baidu.mapapi.model.LatLng

@Composable
fun BaiduMapView(
    modifier: Modifier = Modifier,
    initialLatitude: Double = 39.9042,
    initialLongitude: Double = 116.4074,
    zoomLevel: Float = 15f,
    enableMyLocation: Boolean = false,
    onMapReady: (BaiduMap) -> Unit = {}
) {
    val context = LocalContext.current
    
    val mapView = remember {
        MapView(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
    }
    
    // 处理MapView的生命周期
    DisposableEffect(Unit) {
        // 当组件进入组合树时
        mapView.onResume()
        
        onDispose {
            // 当组件离开组合树时
            mapView.onPause()
            mapView.onDestroy()
        }
    }
    
    AndroidView(
        factory = { mapView },
        modifier = modifier.fillMaxSize()
    ) {view ->
        val baiduMap = view.map
        
        // 设置地图类型为普通地图
        baiduMap.mapType = BaiduMap.MAP_TYPE_NORMAL
        
        // 禁用百度地图SDK的自动定位功能
        baiduMap.isMyLocationEnabled = false
        
        // 设置地图初始位置
        val center = LatLng(initialLatitude, initialLongitude)
        val mapStatus = com.baidu.mapapi.map.MapStatus.Builder()
            .target(center)
            .zoom(zoomLevel)
            .build()
        baiduMap.setMapStatus(com.baidu.mapapi.map.MapStatusUpdateFactory.newMapStatus(mapStatus))
        
        // 回调地图就绪
        onMapReady(baiduMap)
    }
}
