package com.example.locationchanger.data.repository

import android.content.Context
import com.example.locationchanger.domain.model.City
import com.example.locationchanger.domain.model.Province
import com.example.locationchanger.util.JsonLoader
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever

class AdministrativeRegionRepositoryImplTest {
    
    @Mock
    private lateinit var context: Context
    
    @Mock
    private lateinit var jsonLoader: JsonLoader
    
    private lateinit var repository: AdministrativeRegionRepositoryImpl
    
    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        repository = AdministrativeRegionRepositoryImpl(context, jsonLoader)
    }
    
    @Test
    fun `getAllProvinces should return empty list when json loading fails`() = runTest {
        whenever(jsonLoader.loadAdministrativeRegions(context)).thenReturn(emptyList())
        
        val result = repository.getAllProvinces()
        
        assertThat(result).isEmpty()
    }
    
    @Test
    fun `getAllProvinces should return cached data on second call`() = runTest {
        val provinces = listOf(
            Province("北京市", listOf(City("北京市", listOf("东城区", "西城区"))))
        )
        whenever(jsonLoader.loadAdministrativeRegions(context)).thenReturn(provinces)
        
        val result1 = repository.getAllProvinces()
        val result2 = repository.getAllProvinces()
        
        assertThat(result1).hasSize(1)
        assertThat(result2).hasSize(1)
        assertThat(result1).isEqualTo(result2)
    }
    
    @Test
    fun `getProvinceByName should return null when not found`() = runTest {
        whenever(jsonLoader.loadAdministrativeRegions(context)).thenReturn(emptyList())
        
        val result = repository.getProvinceByName("不存在的省份")
        
        assertThat(result).isNull()
    }
    
    @Test
    fun `getProvinceByName should return province when found`() = runTest {
        val provinces = listOf(
            Province("北京市", listOf(City("北京市", listOf("东城区", "西城区"))))
        )
        whenever(jsonLoader.loadAdministrativeRegions(context)).thenReturn(provinces)
        
        val result = repository.getProvinceByName("北京市")
        
        assertThat(result).isNotNull()
        assertThat(result!!.name).isEqualTo("北京市")
    }
    
    @Test
    fun `getCitiesByProvince should return empty list when province not found`() = runTest {
        whenever(jsonLoader.loadAdministrativeRegions(context)).thenReturn(emptyList())
        
        val result = repository.getCitiesByProvince("不存在的省份")
        
        assertThat(result).isEmpty()
    }
    
    @Test
    fun `getCitiesByProvince should return city names when province found`() = runTest {
        val provinces = listOf(
            Province("北京市", listOf(
                City("北京市", listOf("东城区", "西城区")),
                City("朝阳区", listOf("朝阳街道", "三里屯"))
            ))
        )
        whenever(jsonLoader.loadAdministrativeRegions(context)).thenReturn(provinces)
        
        val result = repository.getCitiesByProvince("北京市")
        
        assertThat(result).hasSize(2)
        assertThat(result[0]).isEqualTo("北京市")
        assertThat(result[1]).isEqualTo("朝阳区")
    }
    
    @Test
    fun `getDistrictsByCity should return empty list when province not found`() = runTest {
        whenever(jsonLoader.loadAdministrativeRegions(context)).thenReturn(emptyList())
        
        val result = repository.getDistrictsByCity("不存在的省份", "不存在的城市")
        
        assertThat(result).isEmpty()
    }
    
    @Test
    fun `getDistrictsByCity should return empty list when city not found`() = runTest {
        val provinces = listOf(
            Province("北京市", listOf(City("北京市", listOf("东城区", "西城区"))))
        )
        whenever(jsonLoader.loadAdministrativeRegions(context)).thenReturn(provinces)
        
        val result = repository.getDistrictsByCity("北京市", "不存在的城市")
        
        assertThat(result).isEmpty()
    }
    
    @Test
    fun `getDistrictsByCity should return districts when city found`() = runTest {
        val provinces = listOf(
            Province("北京市", listOf(City("北京市", listOf("东城区", "西城区", "朝阳区"))))
        )
        whenever(jsonLoader.loadAdministrativeRegions(context)).thenReturn(provinces)
        
        val result = repository.getDistrictsByCity("北京市", "北京市")
        
        assertThat(result).hasSize(3)
        assertThat(result[0]).isEqualTo("东城区")
        assertThat(result[1]).isEqualTo("西城区")
        assertThat(result[2]).isEqualTo("朝阳区")
    }
    
    @Test
    fun `getAllProvincesFlow should return provinces`() = runTest {
        val provinces = listOf(
            Province("北京市", listOf(City("北京市", listOf("东城区", "西城区"))))
        )
        whenever(jsonLoader.loadAdministrativeRegions(context)).thenReturn(provinces)
        
        val result = repository.getAllProvincesFlow().first()
        
        assertThat(result).hasSize(1)
        assertThat(result[0].name).isEqualTo("北京市")
    }
}
