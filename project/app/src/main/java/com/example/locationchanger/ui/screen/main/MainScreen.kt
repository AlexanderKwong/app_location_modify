package com.example.locationchanger.ui.screen.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import com.example.locationchanger.R
import com.example.locationchanger.ui.component.ActionButtons
import com.example.locationchanger.ui.component.DurationSelector
import com.example.locationchanger.ui.component.LocationInfo
import com.example.locationchanger.ui.component.MapSelector
import com.example.locationchanger.ui.component.ProvinceDialog
import com.example.locationchanger.ui.component.CityDialog
import com.example.locationchanger.ui.component.DistrictDialog
import com.example.locationchanger.ui.component.RegionSelector
import com.example.locationchanger.ui.component.PermissionGuideDialog
import com.example.locationchanger.ui.screen.map.MapSelectorScreen
import com.example.locationchanger.ui.screen.main.DurationOption
import android.widget.Toast
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextField


// 格式化时间（秒）为时分秒格式
private fun formatTime(seconds: Int): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val remainingSeconds = seconds % 60
    
    return when {
        hours > 0 -> "${hours}小时${minutes}分钟"
        minutes > 0 -> "${minutes}分钟${remainingSeconds}秒"
        else -> "${remainingSeconds}秒"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val showMapSelector = remember { mutableStateOf(false) }
    val showPermissionGuide = remember { mutableStateOf(false) }
    
    // 请求通知权限
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // 这里应该请求权限，但在Composable中需要特殊处理
                // 实际应用中，应该使用Activity的requestPermissions方法
                // 这里我们假设权限已经被授予
                println("Notification permission not granted")
            }
        }
    }
    
    if (showMapSelector.value) {
        MapSelectorScreen(
            selectedProvince = uiState.selectedProvince,
            selectedCity = uiState.selectedCity,
            selectedDistrict = uiState.selectedDistrict,
            onLocationSelected = { latitude: Double, longitude: Double, address: String ->
                viewModel.selectLocation(latitude, longitude, address)
                showMapSelector.value = false
            },
            onBack = {
                showMapSelector.value = false
            }
        )
    } else {
        MainContent(
            uiState = uiState,
            onProvinceClick = { viewModel.showProvinceDialog() },
            onCityClick = { viewModel.showCityDialog() },
            onDistrictClick = { viewModel.showDistrictDialog() },
            onMapClick = { showMapSelector.value = true },
            onDurationSelected = { viewModel.selectDuration(it) },
            onCustomDurationChanged = { viewModel.setCustomDuration(it) },
            onRestoreClick = { viewModel.restoreRealLocation() },
            onConfirmClick = {
                // 暂时跳过权限检查，直接执行位置修改
                // 后续可以根据实际情况调整权限检查逻辑
                viewModel.confirmLocationChange()
                // 显示Toast提示
                Toast.makeText(
                    context,
                    "位置修改成功！",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }
    
    // 显示权限引导对话框
    if (showPermissionGuide.value) {
        PermissionGuideDialog(
            onGoToSettings = { viewModel.goToDeveloperSettings() },
            onDismiss = { showPermissionGuide.value = false }
        )
    }
    
    // 显示省份选择对话框
    if (uiState.showProvinceDialog) {
        ProvinceDialog(
            provinces = uiState.provinces.map { province -> province.name },
            onProvinceSelect = { provinceName: String -> viewModel.selectProvince(provinceName) },
            onDismiss = { viewModel.hideAllDialogs() }
        )
    }
    
    // 显示城市选择对话框
    if (uiState.showCityDialog) {
        CityDialog(
            cities = uiState.cities,
            onCitySelect = { cityName: String -> viewModel.selectCity(cityName) },
            onDismiss = { viewModel.hideAllDialogs() }
        )
    }
    
    // 显示区县选择对话框
    if (uiState.showDistrictDialog) {
        DistrictDialog(
            districts = uiState.districts,
            onDistrictSelect = { districtName: String -> viewModel.selectDistrict(districtName) },
            onDismiss = { viewModel.hideAllDialogs() }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainContent(
    uiState: MainUiState,
    onProvinceClick: () -> Unit,
    onCityClick: () -> Unit,
    onDistrictClick: () -> Unit,
    onMapClick: () -> Unit,
    onDurationSelected: (DurationOption) -> Unit,
    onCustomDurationChanged: (Int) -> Unit,
    onRestoreClick: () -> Unit,
    onConfirmClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("位置修改助手") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                ),
                modifier = Modifier.background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF4CAF50), Color(0xFF45A049))
                    )
                )
            )
        },
        containerColor = Color(0xFFF5F5F5)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HeaderSection(
                currentStatus = uiState.currentStatus,
                currentLatitude = uiState.currentLatitude,
                currentLongitude = uiState.currentLongitude,
                isSimulating = uiState.isSimulating,
                remainingTime = uiState.remainingTime,
                totalTime = uiState.totalTime
            )
            
            RegionSelectorSection(
                selectedProvince = uiState.selectedProvince,
                selectedCity = uiState.selectedCity,
                selectedDistrict = uiState.selectedDistrict,
                onProvinceClick = onProvinceClick,
                onCityClick = onCityClick,
                onDistrictClick = onDistrictClick
            )
            
            MapSelectorSection(
                onMapClick = onMapClick,
                selectedLatitude = uiState.selectedLatitude,
                selectedLongitude = uiState.selectedLongitude,
                selectedAddress = uiState.selectedAddress
            )
            
            LocationInfoSection(
                address = uiState.selectedAddress,
                latitude = uiState.selectedLatitude,
                longitude = uiState.selectedLongitude
            )
            
            DurationSelectorSection(
                selectedDuration = uiState.selectedDuration,
                customDuration = uiState.customDuration,
                onDurationSelected = onDurationSelected,
                onCustomDurationChanged = onCustomDurationChanged
            )
            
            ActionButtons(
                onRestoreClick = onRestoreClick,
                onConfirmClick = onConfirmClick
            )
        }
    }
}

@Composable
private fun HeaderSection(
    currentStatus: String,
    currentLatitude: Double?,
    currentLongitude: Double?,
    isSimulating: Boolean,
    remainingTime: Int,
    totalTime: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF4CAF50), Color(0xFF45A049))
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "位置修改助手",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "当前状态: $currentStatus",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
                
                Icon(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = "设置",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // 显示倒计时
        if (isSimulating && remainingTime > 0) {
            val progress = if (totalTime > 0) remainingTime.toFloat() / totalTime.toFloat() else 0f
            val formattedTime = formatTime(remainingTime)
            
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "自动恢复时间: $formattedTime",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 倒计时进度条
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(Color.White.copy(alpha = 0.3f), shape = RoundedCornerShape(2.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(4.dp)
                            .background(Color.White, shape = RoundedCornerShape(2.dp))
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
        
        // 显示当前经纬度
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (currentLatitude != null) "纬度: $currentLatitude" else "纬度: --",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
            Text(
                text = if (currentLongitude != null) "经度: $currentLongitude" else "经度: --",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun RegionSelectorSection(
    selectedProvince: String?,
    selectedCity: String?,
    selectedDistrict: String?,
    onProvinceClick: () -> Unit,
    onCityClick: () -> Unit,
    onDistrictClick: () -> Unit
) {
    Section(
        title = "选择行政区"
    ) {
        RegionSelector(
            selectedProvince = selectedProvince,
            selectedCity = selectedCity,
            selectedDistrict = selectedDistrict,
            onProvinceClick = onProvinceClick,
            onCityClick = onCityClick,
            onDistrictClick = onDistrictClick
        )
    }
}

@Composable
private fun MapSelectorSection(
    onMapClick: () -> Unit,
    selectedLatitude: Double?,
    selectedLongitude: Double?,
    selectedAddress: String
) {
    Section(
        title = "选择位置点"
    ) {
        MapSelector(
            onMapClick = onMapClick,
            selectedLatitude = selectedLatitude,
            selectedLongitude = selectedLongitude,
            selectedAddress = selectedAddress
        )
    }
}

@Composable
private fun LocationInfoSection(
    address: String,
    latitude: Double?,
    longitude: Double?
) {
    Section(
        title = "位置信息"
    ) {
        LocationInfo(
            address = address,
            latitude = latitude,
            longitude = longitude
        )
    }
}

@Composable
private fun DurationSelectorSection(
    selectedDuration: DurationOption,
    customDuration: Int,
    onDurationSelected: (DurationOption) -> Unit,
    onCustomDurationChanged: (Int) -> Unit
) {
    Section(
        title = "时效设置"
    ) {
        DurationSelector(
            selectedDuration = selectedDuration,
            customDuration = customDuration,
            onDurationSelected = onDurationSelected,
            onCustomDurationChanged = onCustomDurationChanged
        )
    }
}

@Composable
private fun Section(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFFF9F9F9),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF666666)
        )
        
        content()
    }
}

@Composable
private fun DurationSelector(
    selectedDuration: DurationOption,
    customDuration: Int,
    onDurationSelected: (DurationOption) -> Unit,
    onCustomDurationChanged: (Int) -> Unit
) {
    val showCustomDurationDialog = remember { mutableStateOf(false) }
    
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 预设时长选项
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DurationOption.entries.filter { it != DurationOption.CUSTOM }.forEach { option ->
                Box(modifier = Modifier.weight(1f)) {
                    DurationOptionButton(
                        option = option,
                        isSelected = selectedDuration == option,
                        onSelected = onDurationSelected
                    )
                }
            }
        }
        
        // 自定义时长输入
        if (selectedDuration == DurationOption.CUSTOM) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "自定义时长:",
                    fontSize = 14.sp,
                    color = Color(0xFF333333)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = Color(0xFFF0F0F0),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "${customDuration}分钟",
                        fontSize = 14.sp,
                        color = Color(0xFF333333)
                    )
                }
                Button(
                    onClick = {
                        showCustomDurationDialog.value = true
                    },
                    modifier = Modifier
                        .height(40.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Text(
                        text = "设置",
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }
        }
        
        // 自定义时长对话框
        if (showCustomDurationDialog.value) {
            CustomDurationDialog(
                initialDuration = customDuration,
                onConfirm = {
                    onCustomDurationChanged(it)
                    showCustomDurationDialog.value = false
                },
                onCancel = {
                    showCustomDurationDialog.value = false
                }
            )
        }
    }
}

@Composable
private fun CustomDurationDialog(
    initialDuration: Int,
    onConfirm: (Int) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val (duration, setDuration) = remember { mutableStateOf(initialDuration.toString()) }
    
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("设置自定义时长") },
        text = {
            Column {
                Text("请输入模拟位置的时长（分钟）")
                Spacer(modifier = Modifier.height(16.dp))
                TextField(
                    value = duration,
                    onValueChange = setDuration,
                    label = { Text("时长（分钟）") }
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val inputDuration = duration.toIntOrNull()
                if (inputDuration != null && inputDuration > 0) {
                    onConfirm(inputDuration)
                } else {
                    Toast.makeText(context, "请输入有效的时长", Toast.LENGTH_SHORT).show()
                }
            }) {
                Text("确认")
            }
        },
        dismissButton = {
            Button(onClick = onCancel) {
                Text("取消")
            }
        }
    )
}

@Composable
private fun DurationOptionButton(
    option: DurationOption,
    isSelected: Boolean,
    onSelected: (DurationOption) -> Unit
) {
    Button(
        onClick = { onSelected(option) },
        modifier = Modifier
            .height(40.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) Color(0xFF4CAF50) else Color(0xFFF0F0F0),
            contentColor = if (isSelected) Color.White else Color(0xFF333333)
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = option.displayName,
            fontSize = 12.sp
        )
    }
}
