package com.example.shieldup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.shieldup.R
import com.example.shieldup.ui.theme.AlertMessageTextStyle
import com.example.shieldup.ui.theme.AlertTitleTextStyle
import com.example.shieldup.ui.theme.PrimaryText

@Composable
fun CustomAlertDialog(
    onDismiss: () -> Unit,
    title: String = "رسالة توعوية!",
    message: String = "بعض الألعاب تخفي ميزات دردشة خطيرة!\n" +
            "راقب إعدادات اللعبة لطفلك دائمًا.\n" +
            "ShieldUP يحميك من المخاطر قبل حدوثها."
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        // خلفية شفافة (بور) تغطي الشاشة بأكملها
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.1f)), // خلفية بور
            contentAlignment = Alignment.Center
        ) {
            // محتوى الـ Dialog الداخلي (خلفية بيضاء)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .border(width = 2.dp, color = PrimaryText, shape = RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // زر الإغلاق (ic_cancel) في الأعلى جهة اليمين
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(32.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_cancel), // استخدم الـ vector الذي أرسلته
                                contentDescription = "إغلاق",
                                tint = Color(0xFFD31717), // اللون الأحمر من الـ vector
                                modifier = Modifier.size(33.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // العنوان
                    Text(
                        text = title,
                        fontSize = 24.sp,
                        style = AlertTitleTextStyle,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // النص التوعوي
                    Text(
                        text = message,
                        style = AlertMessageTextStyle,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}