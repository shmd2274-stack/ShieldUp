package com.example.shieldup.ui.components

import android.content.Intent
import android.provider.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
fun AccessibilityPermissionDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تفعيل خدمة الحماية") },
        text = {
            Text("لتمكين خاصية قفل التطبيقات، يجب تفعيل خدمة ShieldUP في إعدادات إمكانية الوصول")
        },
        confirmButton = {
            Button(
                onClick = {
                    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    context.startActivity(intent)
                    onDismiss()
                }
            ) {
                Text("الذهاب للإعدادات")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("لاحقاً")
            }
        }
    )
}