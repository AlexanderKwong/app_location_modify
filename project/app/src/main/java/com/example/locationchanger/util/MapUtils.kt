package com.example.locationchanger.util

import android.content.Context
import com.baidu.mapapi.SDKInitializer
import com.baidu.mapapi.model.LatLng
import com.baidu.mapapi.search.core.SearchResult
import com.baidu.mapapi.search.geocode.GeoCodeOption
import com.baidu.mapapi.search.geocode.GeoCodeResult
import com.baidu.mapapi.search.geocode.GeoCoder
import com.baidu.mapapi.search.geocode.OnGetGeoCoderResultListener
import com.baidu.mapapi.search.geocode.ReverseGeoCodeOption
import com.baidu.mapapi.search.geocode.ReverseGeoCodeResult

object MapUtils {   
    
    /**
     * 初始化地图SDK
     */
    fun initMapSDK(context: Context) {
        SDKInitializer.initialize(context)
        SDKInitializer.setCoordType(com.baidu.mapapi.CoordType.GCJ02)
    }
    
    /**
     * 地理编码（地址转坐标）
     */
    fun geoCode(address: String, listener: OnGetGeoCoderResultListener) {
        val geoCoder = GeoCoder.newInstance()
        geoCoder.setOnGetGeoCodeResultListener(listener)
        geoCoder.geocode(GeoCodeOption().city("").address(address))
        // 注意：使用完后需要调用 geoCoder.destroy() 释放资源
    }
    
    /**
     * 逆地理编码（坐标转地址）
     */
    fun reverseGeoCode(latitude: Double, longitude: Double, listener: OnGetGeoCoderResultListener) {
        val geoCoder = GeoCoder.newInstance()
        geoCoder.setOnGetGeoCodeResultListener(listener)
        geoCoder.reverseGeoCode(ReverseGeoCodeOption().location(LatLng(latitude, longitude)))
        // 注意：使用完后需要调用 geoCoder.destroy() 释放资源
    }
    
    /**
     * 计算两点之间的距离（米）
     * 使用Haversine公式计算两点之间的距离
     */
    fun calculateDistance(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val R = 6371000.0 // 地球半径（米）
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLng / 2) * Math.sin(dLng / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return R * c
    }
    
    /**
     * 检查地理编码结果是否成功
     */
    fun isGeoCodeSuccess(result: GeoCodeResult?): Boolean {
        return result != null && result.error == SearchResult.ERRORNO.NO_ERROR
    }
    
    /**
     * 检查逆地理编码结果是否成功
     */
    fun isReverseGeoCodeSuccess(result: ReverseGeoCodeResult?): Boolean {
        return result != null && result.error == SearchResult.ERRORNO.NO_ERROR
    }
}
