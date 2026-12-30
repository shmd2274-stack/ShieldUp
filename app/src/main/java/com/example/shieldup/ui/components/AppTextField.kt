package com.example.shieldup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.sp
import com.example.shieldup.ui.theme.PrimaryText

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: Int,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: Painter? = null,
    onTrailingClick: (() -> Unit)? = null,
    readOnly: Boolean = false,
    enabled: Boolean = true,
    onFieldClick: (() -> Unit)? = null,
    isError: Boolean = false,       // <-- new
    errorMessage: String? = null    // <-- new
) {

    val outlineColor = if (isError) Color.Red else Color(0x8A01366D)
    val labelColor = if (value.isNotEmpty()) PrimaryText else Color.LightGray

    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = {
                // Box خلف اللابل لتلوين الخلفية أبيض فقط عند Floating
                Box(
                    modifier = Modifier
                        .background(Color.White)
                        .padding(horizontal = 4.dp) // padding صغير حول النص
                ) {
                    Text(stringResource(id = label))
                }
            },
            singleLine = singleLine,
            readOnly = readOnly,
            enabled = enabled,
            modifier = modifier
                .fillMaxWidth()
                .then(
                    if (onFieldClick != null)
                        Modifier.clickable { onFieldClick() }
                    else Modifier
                ),
            shape = RoundedCornerShape(24.dp),
            visualTransformation = visualTransformation,
            trailingIcon = {
                trailingIcon?.let {
                    IconButton(onClick = { onTrailingClick?.invoke() }) {
                        Icon(
                            painter = it,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = outlineColor,
                unfocusedBorderColor = outlineColor,
                disabledBorderColor = outlineColor,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White,
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledLabelColor = labelColor,
                focusedLabelColor = PrimaryText,
                unfocusedLabelColor = labelColor
            ),
            isError = isError
        )

        if (!errorMessage.isNullOrEmpty()) {
            Text(
                text = errorMessage,
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}