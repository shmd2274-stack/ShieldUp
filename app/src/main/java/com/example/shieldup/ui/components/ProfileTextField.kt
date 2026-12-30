package com.example.shieldup.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ProfileTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false,
    trailingIcon: (@Composable (() -> Unit))? = null
) {

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        readOnly = readOnly,

        placeholder = {
            Text(placeholder,
                color = Color.LightGray
            )
        },

        trailingIcon = trailingIcon,

        singleLine = true,

        modifier = modifier,

        shape = RoundedCornerShape(24.dp),

        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0x8A01366D),
            unfocusedBorderColor = Color(0x8A01366D),

            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        )
    )
}