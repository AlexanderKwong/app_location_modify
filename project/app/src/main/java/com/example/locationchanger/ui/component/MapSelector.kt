package com.example.locationchanger.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.size.Size
import com.example.locationchanger.R
import android.util.Log

@Composable
fun MapSelector(
    modifier: Modifier = Modifier,
    onMapClick: () -> Unit = {},
    selectedLatitude: Double? = null,
    selectedLongitude: Double? = null,
    selectedAddress: String = ""
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(
                color = Color(0xFFE0E0E0),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable {
                onMapClick()
            }
    ) {
        if (selectedLatitude != null && selectedLongitude != null) {
            // 使用百度地图静态地图API显示缩略图
            val staticMapUrl = buildBaiduStaticMapUrl(
                latitude = selectedLatitude,
                longitude = selectedLongitude,
                width = 800,
                height = 400
            )
            Log.d("MapSelector", "静态地图URL: $staticMapUrl")
            
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = staticMapUrl,
                    contentDescription = "地图缩略图",
                    modifier = Modifier.fillMaxSize(),
                    placeholder = painterResource(id = R.drawable.ic_launcher_foreground),
                    error = painterResource(id = R.drawable.ic_launcher_foreground)
                )
                
                // 显示地址信息
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.7f)
                                )
                            )
                        )
                        .padding(12.dp)
                ) {
                    Text(
                        text = selectedAddress,
                        fontSize = 12.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                // 显示加载状态提示
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(
                            color = Color.Black.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(4.dp)
                ) {
                    Text(
                        text = "地图加载中...",
                        fontSize = 10.sp,
                        color = Color.White
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                        contentDescription = "地图图标",
                        tint = Color(0xFF999999),
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = "点击地图选择位置",
                        fontSize = 14.sp,
                        color = Color(0xFF999999),
                        fontWeight = FontWeight.Normal
                    )
                }
            }
        }
    }
}

private fun buildBaiduStaticMapUrl(
    latitude: Double,
    longitude: Double,
    width: Int,
    height: Int,
    zoom: Int = 16
): String {
    // 百度地图静态图API
    // 文档: https://lbsyun.baidu.com/index.php?title=static
    val ak = "r4YzWlF0GcREqPZpiUTp0VEnWRHWaRMd" // 使用项目中的百度地图API Key
    return "https://api.map.baidu.com/staticimage/v2?" +
            "ak=$ak" +
            "&center=$longitude,$latitude" +
            "&width=$width" +
            "&height=$height" +
            "&zoom=$zoom" +
            "&markers=$longitude,$latitude" +
            "&markerStyles=large,0xFF00BFFF,1" + // 蓝色大标记
            "&scale=2" + // 高清图
            "&traffic=off" + // 关闭交通图层
            "&labels=on" + // 开启标签
            "&maptype=normal" // 普通地图类型
}
