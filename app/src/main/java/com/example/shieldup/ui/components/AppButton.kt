package com.example.shieldup.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.shieldup.R
import com.example.shieldup.ui.theme.AppButtonTextStyle
import com.example.shieldup.ui.theme.SecoundaryText
@Composable
fun AppButton(
    text: String = stringResource(id = R.string.start_now),
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .background(
                color = if (enabled) Color.Transparent else Color.Gray.copy(alpha = 0.4f),
                shape = shape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {

        Image(
            painter = painterResource(id = R.drawable.button_background_image),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.FillBounds
        )

        Text(
            text = text,
            style = AppButtonTextStyle,
            color = SecoundaryText
        )
    }
}
@Preview(showBackground = true)
@Composable
fun WelcomeButtonPreview() {
    AppButton(
        text = "ابدأ الآن", // ممكن تغيرها لأي نص
        onClick = { /* لا شيء أثناء الـ Preview */ }
    )
}