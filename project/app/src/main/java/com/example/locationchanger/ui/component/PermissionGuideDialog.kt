package com.example.locationchanger.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.locationchanger.R

@Composable
fun PermissionGuideDialog(
    onGoToSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "需要开启模拟位置权限",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "为了使用位置修改功能，需要在开发者选项中开启模拟位置权限：",
                    fontSize = 14.sp
                )
                Text(
                    text = "1. 进入设置 > 系统 > 开发者选项",
                    fontSize = 14.sp
                )
                Text(
                    text = "2. 找到'允许模拟位置'或'选择模拟位置应用'",
                    fontSize = 14.sp
                )
                Text(
                    text = "3. 开启权限并选择本应用",
                    fontSize = 14.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onGoToSettings,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Text(text = "前往设置")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Text(text = "取消")
            }
        }
    )
}
