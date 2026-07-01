package com.example.locationchanger.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProvinceDialog(
    provinces: List<String>,
    onProvinceSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "选择省份", fontWeight = FontWeight.Bold)
        },
        text = {
            Box(modifier = Modifier.height(400.dp)) {
                LazyColumn {
                    items(provinces) {
                        ProvinceItem(
                            provinceName = it,
                            onProvinceSelect = {
                                onProvinceSelect(it)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "取消")
            }
        }
    )
}

@Composable
fun CityDialog(
    cities: List<String>,
    onCitySelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "选择城市", fontWeight = FontWeight.Bold)
        },
        text = {
            Box(modifier = Modifier.height(400.dp)) {
                LazyColumn {
                    items(cities) {
                        CityItem(
                            cityName = it,
                            onCitySelect = {
                                onCitySelect(it)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "取消")
            }
        }
    )
}

@Composable
fun DistrictDialog(
    districts: List<String>,
    onDistrictSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "选择区县", fontWeight = FontWeight.Bold)
        },
        text = {
            Box(modifier = Modifier.height(400.dp)) {
                LazyColumn {
                    items(districts) {
                        DistrictItem(
                            districtName = it,
                            onDistrictSelect = {
                                onDistrictSelect(it)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "取消")
            }
        }
    )
}

@Composable
private fun ProvinceItem(
    provinceName: String,
    onProvinceSelect: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable { onProvinceSelect() }
            .padding(vertical = 16.dp, horizontal = 24.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = provinceName,
            fontSize = 16.sp,
            color = Color.Black
        )
    }
}

@Composable
private fun CityItem(
    cityName: String,
    onCitySelect: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable { onCitySelect() }
            .padding(vertical = 16.dp, horizontal = 24.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = cityName,
            fontSize = 16.sp,
            color = Color.Black
        )
    }
}

@Composable
private fun DistrictItem(
    districtName: String,
    onDistrictSelect: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable { onDistrictSelect() }
            .padding(vertical = 16.dp, horizontal = 24.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = districtName,
            fontSize = 16.sp,
            color = Color.Black
        )
    }
}
