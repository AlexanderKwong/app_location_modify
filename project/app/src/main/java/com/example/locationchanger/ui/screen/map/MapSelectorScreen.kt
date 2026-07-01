package com.example.locationchanger.ui.screen.map

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.activity.compose.BackHandler
import com.baidu.mapapi.map.BaiduMap
import com.baidu.mapapi.map.MapStatusUpdateFactory
import com.baidu.mapapi.model.LatLng
import android.location.LocationManager
import android.content.Context
import android.location.Location
import com.baidu.mapapi.search.geocode.GeoCoder
import com.baidu.mapapi.search.geocode.OnGetGeoCoderResultListener
import com.baidu.mapapi.search.geocode.ReverseGeoCodeOption
import com.baidu.mapapi.search.geocode.GeoCodeOption
import com.baidu.mapapi.search.geocode.GeoCodeResult
import com.baidu.mapapi.search.geocode.ReverseGeoCodeResult
import com.example.locationchanger.R
import com.example.locationchanger.ui.component.BaiduMapView
import androidx.compose.ui.platform.LocalContext
import android.util.Log

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapSelectorScreen(
    selectedProvince: String? = null,
    selectedCity: String? = null,
    selectedDistrict: String? = null,
    onLocationSelected: (Double, Double, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    
    // 处理系统返回键
    BackHandler {
        onBack()
    }
    
    // 计算初始经纬度
    val (initialLatitude, initialLongitude) = if (selectedProvince != null && selectedCity != null && selectedDistrict != null) {
        // 省市县已选择，使用百度地图地理编码搜索位置
        val address = "$selectedProvince$selectedCity$selectedDistrict"
        // 这里需要实现地理编码，暂时返回北京中心
        Pair(39.9042, 116.4074)
    } else {
        // 省市县未选择，使用GPS定位
        getCurrentLocation(context) ?: Pair(39.9042, 116.4074)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("地图选择") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = "返回"
                        )
                    }
                }
            )
        }
    ) {
        BaiduMapView(
            modifier = Modifier
                .fillMaxSize()
                .padding(it),
            initialLatitude = initialLatitude,
            initialLongitude = initialLongitude,
            zoomLevel = 15f,
            enableMyLocation = false,
            onMapReady = { baiduMap ->
                Log.d("MapSelectorScreen", "地图初始化成功")
                
                // 设置地图点击事件
                baiduMap.setOnMapClickListener(object : BaiduMap.OnMapClickListener {
                    override fun onMapClick(latLng: LatLng) {
                        Log.d("MapSelectorScreen", "地图点击: ${latLng.latitude}, ${latLng.longitude}")
                        // 获取点击位置的坐标
                        val latitude = latLng.latitude
                        val longitude = latLng.longitude
                        
                        // 移动地图到点击位置
                        baiduMap.animateMapStatus(
                            MapStatusUpdateFactory.newLatLng(latLng)
                        )
                        
                        // 实现逆地理编码获取地址
                        getAddressFromLocation(latLng) { address ->
                            val finalAddress = address ?: "${latitude.toFloat()}, ${longitude.toFloat()}"
                            Log.d("MapSelectorScreen", "获取地址: $finalAddress")
                            // 回调位置选择结果
                            onLocationSelected(latitude, longitude, finalAddress)
                        }
                    }
                    
                    override fun onMapPoiClick(poi: com.baidu.mapapi.map.MapPoi) {
                        // 处理POI点击
                    }
                })
                
                // 如果省市县已选择，执行地理编码搜索
                if (selectedProvince != null && selectedCity != null && selectedDistrict != null) {
                    val address = "$selectedProvince$selectedCity$selectedDistrict"
                    Log.d("MapSelectorScreen", "搜索地址: $address")
                    searchLocationByAddress(selectedCity, address) { latLng, addressResult ->
                        if (latLng != null) {
                            Log.d("MapSelectorScreen", "搜索结果: ${latLng.latitude}, ${latLng.longitude}")
                            // 移动地图到搜索结果位置
                            baiduMap.animateMapStatus(
                                MapStatusUpdateFactory.newLatLng(latLng)
                            )
                        } else {
                            Log.d("MapSelectorScreen", "搜索失败")
                        }
                    }
                }
            }
        )
    }
}

// 获取当前GPS位置
private fun getCurrentLocation(context: Context): Pair<Double, Double>? {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    
    // 检查GPS是否开启
    val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
    if (!isGpsEnabled) {
        return null
    }
    
    try {
        // 请求位置更新
        val location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        if (location != null) {
            return Pair(location.latitude, location.longitude)
        }
    } catch (e: SecurityException) {
        // 没有定位权限
        e.printStackTrace()
    }
    
    return null
}

// 根据地址搜索位置
private fun searchLocationByAddress(city: String, address: String, callback: (LatLng?, String?) -> Unit) {
    val geoCoder = GeoCoder.newInstance()
    
    geoCoder.setOnGetGeoCodeResultListener(object : OnGetGeoCoderResultListener {
        override fun onGetGeoCodeResult(result: GeoCodeResult) {
            if (result == null || result.location == null) {
                callback(null, null)
            } else {
                val latLng = result.location
                callback(latLng, result.address)
            }
            geoCoder.destroy()
        }
        
        override fun onGetReverseGeoCodeResult(result: ReverseGeoCodeResult) {
            // 不需要处理
        }
    })
    
    // 执行地理编码，使用城市参数提高准确性
    geoCoder.geocode(GeoCodeOption().city(city).address(address))
}

// 根据位置获取地址
private fun getAddressFromLocation(latLng: LatLng, callback: (String?) -> Unit) {
    val geoCoder = GeoCoder.newInstance()
    
    geoCoder.setOnGetGeoCodeResultListener(object : OnGetGeoCoderResultListener {
        override fun onGetGeoCodeResult(result: GeoCodeResult) {
            // 不需要处理
        }
        
        override fun onGetReverseGeoCodeResult(result: ReverseGeoCodeResult) {
            if (result == null || result.address == null) {
                callback(null)
            } else {
                callback(result.address)
            }
            geoCoder.destroy()
        }
    })
    
    // 执行逆地理编码
    geoCoder.reverseGeoCode(ReverseGeoCodeOption().location(latLng))
}
