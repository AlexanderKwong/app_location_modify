package com.example.locationchanger.data.repository

import app.cash.turbine.test
import com.example.locationchanger.data.local.datastore.SettingsManager
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class AppSettingsRepositoryImplTest {
    
    @Mock
    private lateinit var settingsManager: SettingsManager
    
    @Mock
    private lateinit var context: android.content.Context
    
    private lateinit var repository: AppSettingsRepositoryImpl
    
    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        repository = AppSettingsRepositoryImpl(settingsManager, context)
    }
    
    @Test
    fun `getDefaultDuration should return flow from settings manager`() = runTest {
        whenever(settingsManager.defaultDuration).thenReturn(flowOf(30))
        
        val result = repository.getDefaultDuration()
        
        result.test {
            assertThat(awaitItem()).isEqualTo(30)
            awaitComplete()
        }
    }
    
    @Test
    fun `setDefaultDuration should call settings manager`() = runTest {
        repository.setDefaultDuration(60)
        
        verify(settingsManager).setDefaultDuration(60)
    }
    
    @Test
    fun `getEnableRandomOffset should return flow from settings manager`() = runTest {
        whenever(settingsManager.enableRandomOffset).thenReturn(flowOf(true))
        
        val result = repository.getEnableRandomOffset()
        
        result.test {
            assertThat(awaitItem()).isTrue()
            awaitComplete()
        }
    }
    
    @Test
    fun `setEnableRandomOffset should call settings manager`() = runTest {
        repository.setEnableRandomOffset(false)
        
        verify(settingsManager).setEnableRandomOffset(false)
    }
    
    @Test
    fun `getRandomOffsetRadius should return flow from settings manager`() = runTest {
        whenever(settingsManager.randomOffsetRadius).thenReturn(flowOf(100f))
        
        val result = repository.getRandomOffsetRadius()
        
        result.test {
            assertThat(awaitItem()).isEqualTo(100f)
            awaitComplete()
        }
    }
    
    @Test
    fun `setRandomOffsetRadius should call settings manager`() = runTest {
        repository.setRandomOffsetRadius(200f)
        
        verify(settingsManager).setRandomOffsetRadius(200f)
    }
    
    @Test
    fun `getDefaultAccuracy should return flow from settings manager`() = runTest {
        whenever(settingsManager.defaultAccuracy).thenReturn(flowOf(1f))
        
        val result = repository.getDefaultAccuracy()
        
        result.test {
            assertThat(awaitItem()).isEqualTo(1f)
            awaitComplete()
        }
    }
    
    @Test
    fun `setDefaultAccuracy should call settings manager`() = runTest {
        repository.setDefaultAccuracy(5f)
        
        verify(settingsManager).setDefaultAccuracy(5f)
    }
    
    @Test
    fun `getThemeMode should return flow from settings manager`() = runTest {
        whenever(settingsManager.themeMode).thenReturn(flowOf("dark"))
        
        val result = repository.getThemeMode()
        
        result.test {
            assertThat(awaitItem()).isEqualTo("dark")
            awaitComplete()
        }
    }
    
    @Test
    fun `setThemeMode should call settings manager`() = runTest {
        repository.setThemeMode("light")
        
        verify(settingsManager).setThemeMode("light")
    }
    
    @Test
    fun `getLastSelectedProvince should return flow from settings manager`() = runTest {
        whenever(settingsManager.lastSelectedProvince).thenReturn(flowOf("北京市"))
        
        val result = repository.getLastSelectedProvince()
        
        result.test {
            assertThat(awaitItem()).isEqualTo("北京市")
            awaitComplete()
        }
    }
    
    @Test
    fun `setLastSelectedProvince should call settings manager`() = runTest {
        repository.setLastSelectedProvince("上海市")
        
        verify(settingsManager).setLastSelectedProvince("上海市")
    }
    
    @Test
    fun `getLastSelectedCity should return flow from settings manager`() = runTest {
        whenever(settingsManager.lastSelectedCity).thenReturn(flowOf("北京市"))
        
        val result = repository.getLastSelectedCity()
        
        result.test {
            assertThat(awaitItem()).isEqualTo("北京市")
            awaitComplete()
        }
    }
    
    @Test
    fun `setLastSelectedCity should call settings manager`() = runTest {
        repository.setLastSelectedCity("上海市")
        
        verify(settingsManager).setLastSelectedCity("上海市")
    }
    
    @Test
    fun `getLastSelectedDistrict should return flow from settings manager`() = runTest {
        whenever(settingsManager.lastSelectedDistrict).thenReturn(flowOf("东城区"))
        
        val result = repository.getLastSelectedDistrict()
        
        result.test {
            assertThat(awaitItem()).isEqualTo("东城区")
            awaitComplete()
        }
    }
    
    @Test
    fun `setLastSelectedDistrict should call settings manager`() = runTest {
        repository.setLastSelectedDistrict("西城区")
        
        verify(settingsManager).setLastSelectedDistrict("西城区")
    }
    
    @Test
    fun `getMockLocationEnabled should return flow from settings manager`() = runTest {
        whenever(settingsManager.mockLocationEnabled).thenReturn(flowOf(true))
        
        val result = repository.getMockLocationEnabled()
        
        result.test {
            assertThat(awaitItem()).isTrue()
            awaitComplete()
        }
    }
    
    @Test
    fun `setMockLocationEnabled should call settings manager`() = runTest {
        repository.setMockLocationEnabled(false)
        
        verify(settingsManager).setMockLocationEnabled(false)
    }
    
    @Test
    fun `clearAllSettings should call settings manager`() = runTest {
        repository.clearAllSettings()
        
        verify(settingsManager).clearAllSettings()
    }
}
