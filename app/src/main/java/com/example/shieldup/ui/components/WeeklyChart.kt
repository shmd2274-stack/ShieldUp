package com.example.shieldup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shieldup.domain.model.WeeklyChartData
import com.example.shieldup.ui.theme.DINNextArabic
import com.example.shieldup.ui.theme.GrayLight
import kotlin.collections.forEach

@Composable
fun WeeklyChart(data: List<WeeklyChartData>) {
    val maxHeight = 120.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        data.forEach { item ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height(maxHeight * item.value.coerceIn(0.1f, 1f))
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (item.value > 0.7f) Color(0xFF942929)
                            else Color(0xFF01366D)
                        )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.day,
                    maxLines = 1,
                    softWrap = false,
                    fontSize = 9.sp,
                    fontFamily = DINNextArabic,
                    fontWeight = FontWeight.Medium,
                    color = GrayLight
                )
            }
        }
    }
}