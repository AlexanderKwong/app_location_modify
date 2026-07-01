package com.example.locationchanger.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RegionSelector(
    selectedProvince: String?,
    selectedCity: String?,
    selectedDistrict: String?,
    onProvinceClick: () -> Unit,
    onCityClick: () -> Unit,
    onDistrictClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RegionButton(
            text = selectedProvince ?: "选择省份",
            onClick = onProvinceClick,
            modifier = Modifier.weight(1f)
        )
        
        RegionButton(
            text = selectedCity ?: "选择城市",
            onClick = onCityClick,
            modifier = Modifier.weight(1f),
            enabled = selectedProvince != null
        )
        
        RegionButton(
            text = selectedDistrict ?: "选择区县",
            onClick = onDistrictClick,
            modifier = Modifier.weight(1f),
            enabled = selectedCity != null
        )
    }
}

@Composable
private fun RegionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .background(
                color = if (enabled) Color.White else Color(0xFFF5F5F5),
                shape = RoundedCornerShape(8.dp)
            )
            .border(
                width = 1.dp,
                color = if (enabled) Color(0xFFDDDDDD) else Color(0xFFEEEEEE),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(enabled = enabled) { onClick() }
            .padding(vertical = 8.dp, horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            color = if (enabled) Color.Black else Color.Gray,
            fontWeight = if (enabled) FontWeight.Normal else FontWeight.Light
        )
    }
}