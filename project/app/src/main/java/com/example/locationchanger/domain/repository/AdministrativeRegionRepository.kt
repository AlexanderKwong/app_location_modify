package com.example.locationchanger.domain.repository

import com.example.locationchanger.domain.model.Province
import kotlinx.coroutines.flow.Flow

interface AdministrativeRegionRepository {
    suspend fun getAllProvinces(): List<Province>
    
    suspend fun getProvinceByName(name: String): Province?
    
    suspend fun getCitiesByProvince(provinceName: String): List<String>
    
    suspend fun getDistrictsByCity(provinceName: String, cityName: String): List<String>
    
    fun getAllProvincesFlow(): Flow<List<Province>>
}
