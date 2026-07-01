package com.example.locationchanger.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.locationchanger.ui.screen.main.DurationOption

@Composable
fun DurationSelector(
    selectedDuration: DurationOption,
    customDuration: Int,
    onDurationSelected: (DurationOption) -> Unit,
    onCustomDurationChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        DurationButtons(
            selectedDuration = selectedDuration,
            onDurationSelected = onDurationSelected
        )
        
        CustomDurationInput(
            customDuration = customDuration,
            onCustomDurationChanged = onCustomDurationChanged,
            isSelected = selectedDuration == DurationOption.CUSTOM
        )
    }
}

@Composable
private fun DurationButtons(
    selectedDuration: DurationOption,
    onDurationSelected: (DurationOption) -> Unit
) {
    val durations = listOf(
        DurationOption.FIFTEEN_MINUTES,
        DurationOption.THIRTY_MINUTES,
        DurationOption.ONE_HOUR,
        DurationOption.TWO_HOURS,
        DurationOption.PERMANENT
    )
    
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DurationButton(
                duration = durations[0],
                isSelected = selectedDuration == durations[0],
                onClick = { onDurationSelected(durations[0]) },
                modifier = Modifier.weight(1f)
            )
            
            DurationButton(
                duration = durations[1],
                isSelected = selectedDuration == durations[1],
                onClick = { onDurationSelected(durations[1]) },
                modifier = Modifier.weight(1f)
            )
            
            DurationButton(
                duration = durations[2],
                isSelected = selectedDuration == durations[2],
                onClick = { onDurationSelected(durations[2]) },
                modifier = Modifier.weight(1f)
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DurationButton(
                duration = durations[3],
                isSelected = selectedDuration == durations[3],
                onClick = { onDurationSelected(durations[3]) },
                modifier = Modifier.weight(1f)
            )
            
            DurationButton(
                duration = durations[4],
                isSelected = selectedDuration == durations[4],
                onClick = { onDurationSelected(durations[4]) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DurationButton(
    duration: DurationOption,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .background(
                color = if (isSelected) Color(0xFF4CAF50) else Color.White,
                shape = RoundedCornerShape(8.dp)
            )
            .border(
                width = 1.dp,
                color = if (isSelected) Color(0xFF4CAF50) else Color(0xFFDDDDDD),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 12.dp),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Text(
            text = duration.displayName,
            fontSize = 14.sp,
            color = if (isSelected) Color.White else Color.Black,
            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
        )
    }
}

@Composable
private fun CustomDurationInput(
    customDuration: Int,
    onCustomDurationChanged: (Int) -> Unit,
    isSelected: Boolean
) {
    OutlinedTextField(
        value = customDuration.toString(),
        onValueChange = { newValue ->
            newValue.toIntOrNull()?.let { onCustomDurationChanged(it) }
        },
        label = { Text("自定义时长（分钟）") },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true
    )
}