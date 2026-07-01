package com.example.locationchanger.util

import android.content.Context
import com.example.locationchanger.domain.model.City
import com.example.locationchanger.domain.model.Province
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.InputStreamReader

@Serializable
private data class ProvinceData(
    val name: String,
    val cities: List<CityData>
)

@Serializable
private data class CityData(
    val name: String,
    val districts: List<String>
)

object JsonUtils {
    
    fun loadAdministrativeRegions(context: Context): List<Province> {
        return try {
            val inputStream = context.assets.open("administrative_regions.json")
            val reader = BufferedReader(InputStreamReader(inputStream))
            val jsonString = reader.use { it.readText() }
            
            val provinceDataList = Json.decodeFromString<List<ProvinceData>>(jsonString)
            
            provinceDataList.map { provinceData ->
                Province(
                    name = provinceData.name,
                    cities = provinceData.cities.map { cityData ->
                        City(
                            name = cityData.name,
                            districts = cityData.districts
                        )
                    }
                )
            }
        } catch (e: Exception) {
            // 如果加载失败，返回空列表
            e.printStackTrace()
            emptyList()
        }
    }
}
