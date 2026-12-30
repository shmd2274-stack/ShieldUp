package com.example.shieldup.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.shieldup.R
import com.example.shieldup.ui.theme.PrimaryText
import com.example.shieldup.ui.theme.SecoundaryText

@Composable
fun AppTopBar(
    config: TopBarUiState,
    onBackClick: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
    ) {

        Image(
            painter = painterResource(id = R.drawable.navbar_image),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        // Back Button
        if (config.showBack) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 52.dp, start = 20.dp)
                    .size(35.dp)
                    .clip(CircleShape)
                    .background(SecoundaryText)
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = "Back",
                    tint = PrimaryText
                )
            }
        }

        // Custom Icon
        config.icon?.let { iconRes ->
            config.onIconClick?.let {
                IconButton(
                    onClick = it,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 58.dp, start = 20.dp)
                        .size(30.dp)
                ) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }

        // Logo
        if (config.showLogo) {
            Image(
                painter = painterResource(id = R.drawable.small_logo),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(horizontal = 10.dp)
                    .size(60.dp)
            )
        }
    }
}