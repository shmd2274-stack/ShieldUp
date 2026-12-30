package com.example.shieldup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.shieldup.R
import com.example.shieldup.domain.model.PermissionType

@Composable
fun PermissionsIcons(permissions: List<PermissionType>) {

    val allPermissions = listOf(
        PermissionType.CAMERA,
        PermissionType.MICROPHONE,
        PermissionType.LOCATION,
        PermissionType.STORAGE
    )

    Box(
        modifier = Modifier
            .width(155.dp)
            .height(42.dp)
            .clip(RoundedCornerShape(20.dp)) // 👈 مهم
            .paint(
                painter = painterResource(R.drawable.permessions_bg),
                contentScale = ContentScale.Crop
            )
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            allPermissions.forEachIndexed { index, permission ->

                val iconRes = when (permission) {
                    PermissionType.CAMERA -> R.drawable.ic_camera
                    PermissionType.MICROPHONE -> R.drawable.ic_mic
                    PermissionType.LOCATION -> R.drawable.ic_location
                    PermissionType.STORAGE -> R.drawable.ic_storage
                }

                val isEnabled = permissions.contains(permission)

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        tint = if (isEnabled)
                            Color.White // 👈 أبيض عشان يبان على الخلفية
                        else
                            Color(0xFFA0AEC0), // 👈 أبيض شفاف
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (index != allPermissions.lastIndex) {
                    Spacer(
                        modifier = Modifier
                            .height(20.dp)
                            .padding(horizontal = 3.dp)
                            .width(1.dp)
                            .background(Color(0x33FFFFFF)) // 👈 خط أبيض شفاف
                    )
                }
            }
        }
    }
}