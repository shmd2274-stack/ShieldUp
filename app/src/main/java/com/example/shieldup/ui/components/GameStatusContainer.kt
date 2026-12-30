package com.example.shieldup.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.shieldup.R
import com.example.shieldup.domain.model.Game
import com.example.shieldup.ui.theme.gameTextStyle

@Composable
fun GameStatusContainer(game: Game) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // اسم اللعبة
        Text(
            text = game.name,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
            style = gameTextStyle
        )

        // تم التثبيت
        Box(
            modifier = Modifier
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            if (game.isInstalled) {
                AppStatus(1)
            }else{
                AppStatus(2)
            }
        }

        // لم يتم التثبيت
        Box(
            modifier = Modifier
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            if (!game.isInstalled) {
                AppStatus(0)
            }else{
                AppStatus(2)
            }
        }
    }
}
@Composable
fun AppStatus(isInstalled: Int) {

    val backgroundColor = when (isInstalled) {
        1 -> Color(0xFF79B256) // أخضر
        0 -> Color(0xFF7C7C7C) // رمادي
        else -> Color.Unspecified
    }
    Icon(
        painter = painterResource(R.drawable.app_status),
        contentDescription = null,
        tint = backgroundColor
    )

}