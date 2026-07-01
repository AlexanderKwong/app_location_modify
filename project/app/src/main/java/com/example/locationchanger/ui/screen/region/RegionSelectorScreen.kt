package com.example.locationchanger.ui.screen.region

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import android.util.Log
import com.example.locationchanger.domain.repository.AdministrativeRegionRepository
import com.example.locationchanger.ui.theme.LocationChangerTheme
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegionSelectorScreen(
    administrativeRegionRepository: AdministrativeRegionRepository,
    onRegionSelected: (province: String, city: String, district: String) -> Unit,
    onBack: () -> Unit
) {
    LocationChangerTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("选择地区") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icons.Default.ArrowBack
                        }
                    }
                )
            }
        ) {
            RegionSelectorContent(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(it)
                    .padding(16.dp),
                administrativeRegionRepository = administrativeRegionRepository,
                onRegionSelected = onRegionSelected
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegionSelectorContent(
    modifier: Modifier = Modifier,
    administrativeRegionRepository: AdministrativeRegionRepository,
    onRegionSelected: (province: String, city: String, district: String) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    
    var provinces by remember { mutableStateOf<List<String>>(emptyList()) }
    var cities by remember { mutableStateOf<List<String>>(emptyList()) }
    var districts by remember { mutableStateOf<List<String>>(emptyList()) }
    
    var selectedProvince by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf("") }
    var selectedDistrict by remember { mutableStateOf("") }
    
    var isLoading by remember { mutableStateOf(true) }
    
    // 加载省份数据
    LaunchedEffect(Unit) {
        coroutineScope.launch {
            try {
                val provinceList = administrativeRegionRepository.getAllProvinces()
                provinces = provinceList.map { it.name }
                Log.d("RegionSelector", "Loaded provinces: $provinces")
                if (provinces.isNotEmpty()) {
                    selectedProvince = provinces[0]
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }
    
    // 当省份变化时，加载对应城市
    LaunchedEffect(selectedProvince) {
        if (selectedProvince.isNotEmpty()) {
            coroutineScope.launch {
                try {
                    cities = administrativeRegionRepository.getCitiesByProvince(selectedProvince)
                    Log.d("RegionSelector", "Loaded cities for $selectedProvince: $cities")
                    if (cities.isNotEmpty()) {
                        selectedCity = cities[0]
                    } else {
                        selectedCity = ""
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    cities = emptyList()
                }
            }
        }
    }
    
    // 当城市变化时，加载对应区县
    LaunchedEffect(selectedCity) {
        if (selectedProvince.isNotEmpty() && selectedCity.isNotEmpty()) {
            coroutineScope.launch {
                try {
                    districts = administrativeRegionRepository.getDistrictsByCity(selectedProvince, selectedCity)
                    if (districts.isNotEmpty()) {
                        selectedDistrict = districts[0]
                    } else {
                        selectedDistrict = ""
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    districts = emptyList()
                }
            }
        }
    }
    
    var expandedProvince by remember { mutableStateOf(false) }
    var expandedCity by remember { mutableStateOf(false) }
    var expandedDistrict by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            // 省份选择
            ExposedDropdownMenuBox(
                expanded = expandedProvince,
                onExpandedChange = { expandedProvince = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedProvince,
                    onValueChange = { },
                    label = { Text("省份") },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedProvince)
                    }
                )
                ExposedDropdownMenu(
                    expanded = expandedProvince,
                    onDismissRequest = { expandedProvince = false },
                    modifier = Modifier
                        .heightIn(max = 300.dp)
                        .fillMaxWidth()
                ) {
                    provinces.forEach { province ->
                        DropdownMenuItem(
                            text = { Text(province) },
                            onClick = {
                                selectedProvince = province
                                expandedProvince = false
                            }
                        )
                    }
                }
            }
            
            // 城市选择
            ExposedDropdownMenuBox(
                expanded = expandedCity,
                onExpandedChange = { expandedCity = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedCity,
                    onValueChange = { },
                    label = { Text("城市") },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCity)
                    }
                )
                ExposedDropdownMenu(
                    expanded = expandedCity,
                    onDismissRequest = { expandedCity = false },
                    modifier = Modifier
                        .heightIn(max = 300.dp)
                        .fillMaxWidth()
                ) {
                    cities.forEach { city ->
                        DropdownMenuItem(
                            text = { Text(city) },
                            onClick = {
                                selectedCity = city
                                expandedCity = false
                            }
                        )
                    }
                }
            }
            
            // 区县选择
            ExposedDropdownMenuBox(
                expanded = expandedDistrict,
                onExpandedChange = { expandedDistrict = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedDistrict,
                    onValueChange = { },
                    label = { Text("区县") },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDistrict)
                    }
                )
                ExposedDropdownMenu(
                    expanded = expandedDistrict,
                    onDismissRequest = { expandedDistrict = false },
                    modifier = Modifier
                        .heightIn(max = 300.dp)
                        .fillMaxWidth()
                ) {
                    districts.forEach { district ->
                        DropdownMenuItem(
                            text = { Text(district) },
                            onClick = {
                                selectedDistrict = district
                                expandedDistrict = false
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = {
                    if (selectedProvince.isNotEmpty() && selectedCity.isNotEmpty() && selectedDistrict.isNotEmpty()) {
                        onRegionSelected(selectedProvince, selectedCity, selectedDistrict)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedProvince.isNotEmpty() && selectedCity.isNotEmpty() && selectedDistrict.isNotEmpty()
            ) {
                Text("确认选择")
            }
        }
    }
}
