package com.example.locationchanger.data.repository

import android.content.Context
import com.example.locationchanger.domain.model.City
import com.example.locationchanger.domain.model.Province
import com.example.locationchanger.domain.repository.AdministrativeRegionRepository
import com.example.locationchanger.util.JsonLoader
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdministrativeRegionRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val jsonLoader: JsonLoader
) : AdministrativeRegionRepository {
    
    private var cachedProvinces: List<Province>? = null
    
    override suspend fun getAllProvinces(): List<Province> {
        return cachedProvinces ?: jsonLoader.loadAdministrativeRegions(context).also {
            cachedProvinces = it
        }
    }
    
    override suspend fun getProvinceByName(name: String): Province? {
        val provinces = getAllProvinces()
        return provinces.find { province -> province.name == name }
    }
    
    override suspend fun getCitiesByProvince(provinceName: String): List<String> {
        val province = getProvinceByName(provinceName)
        return province?.cities?.map { city -> city.name } ?: emptyList()
    }
    
    override suspend fun getDistrictsByCity(provinceName: String, cityName: String): List<String> {
        val province = getProvinceByName(provinceName)
        val city = province?.cities?.find { city -> city.name == cityName }
        return city?.districts ?: emptyList()
    }
    
    override fun getAllProvincesFlow(): Flow<List<Province>> {
        return flow {
            emit(getAllProvinces())
        }.flowOn(Dispatchers.IO)
    }
}
