package com.example.locationchanger.ui.screen.main

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.locationchanger.ui.component.ProvinceDialog
import com.example.locationchanger.ui.component.CityDialog
import com.example.locationchanger.ui.component.DistrictDialog
import org.junit.Rule
import org.junit.Test

class LocationSelectionTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun testProvinceDialogDisplay() {
        val provinces = listOf("北京市", "上海市", "广东省")
        var selectedProvince: String? = null
        var dialogDismissed = false
        
        composeTestRule.setContent {
            ProvinceDialog(
                provinces = provinces,
                onProvinceSelect = { province -> selectedProvince = province },
                onDismiss = { dialogDismissed = true }
            )
        }
        
        // 验证对话框标题
        composeTestRule.onNodeWithText("选择省份").assertExists()
        
        // 验证省份列表
        provinces.forEach {
            composeTestRule.onNodeWithText(it).assertExists()
        }
        
        // 点击第一个省份
        composeTestRule.onNodeWithText(provinces[0]).performClick()
        assert(selectedProvince == provinces[0])
    }
    
    @Test
    fun testCityDialogDisplay() {
        val cities = listOf("北京市", "天津市", "石家庄市")
        var selectedCity: String? = null
        var dialogDismissed = false
        
        composeTestRule.setContent {
            CityDialog(
                cities = cities,
                onCitySelect = { city -> selectedCity = city },
                onDismiss = { dialogDismissed = true }
            )
        }
        
        // 验证对话框标题
        composeTestRule.onNodeWithText("选择城市").assertExists()
        
        // 验证城市列表
        cities.forEach {
            composeTestRule.onNodeWithText(it).assertExists()
        }
        
        // 点击第一个城市
        composeTestRule.onNodeWithText(cities[0]).performClick()
        assert(selectedCity == cities[0])
    }
    
    @Test
    fun testDistrictDialogDisplay() {
        val districts = listOf("东城区", "西城区", "朝阳区")
        var selectedDistrict: String? = null
        var dialogDismissed = false
        
        composeTestRule.setContent {
            DistrictDialog(
                districts = districts,
                onDistrictSelect = { district -> selectedDistrict = district },
                onDismiss = { dialogDismissed = true }
            )
        }
        
        // 验证对话框标题
        composeTestRule.onNodeWithText("选择区县").assertExists()
        
        // 验证区县列表
        districts.forEach {
            composeTestRule.onNodeWithText(it).assertExists()
        }
        
        // 点击第一个区县
        composeTestRule.onNodeWithText(districts[0]).performClick()
        assert(selectedDistrict == districts[0])
    }
}