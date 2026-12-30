package com.example.shieldup.ui.screens.auth.otp

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.shieldup.navigation.Screen
import com.example.shieldup.ui.theme.PrimaryText
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import com.example.shieldup.ui.components.TopBarState
import com.example.shieldup.ui.components.TopBarUiState

@Composable
fun OtpScreen(
    email: String,
    navController: NavHostController,
    viewModel: OtpViewModel = hiltViewModel()
) {
    var otpValues by remember { mutableStateOf(List(4) { "" }) }
    val otpState by viewModel.otpState.collectAsState()

    var secondsLeft by remember { mutableIntStateOf(30) }
    var isResendEnabled by remember { mutableStateOf(false) }
    var isVerifying by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        TopBarState.update(
            TopBarUiState(
                showLogo = true,
                showBack = true
            )
        )
    }

    // Countdown Effect
    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        } else {
            isResendEnabled = true
        }
    }

    val context = LocalContext.current
    LaunchedEffect(Unit) {
        viewModel.otpState.collectLatest { state ->
            isVerifying = false
            when (state) {
                true -> {
                    viewModel.onOtpSuccess()
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
                false -> {
                    Toast.makeText(context, "OTP غير صحيح", Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(80.dp))

        Text(
            text = "رمز التحقق",
            style = MaterialTheme.typography.headlineLarge,
            color = PrimaryText
        )

        Spacer(Modifier.height(32.dp))

        // 🔹 OTP Boxes
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            val focusManager = LocalFocusManager.current
            val focusRequesters = List(4) { FocusRequester() } // 4 boxes

            otpValues.forEachIndexed { index, value ->
                OutlinedTextField(
                    value = value,
                    onValueChange = { newValue ->
                        if (newValue.length <= 1 && newValue.all { it.isDigit() }) {
                            otpValues = otpValues.toMutableList().also { it[index] = newValue }

                            // Move focus to next box automatically
                            if (newValue.isNotEmpty() && index < otpValues.size - 1) {
                                focusRequesters[index + 1].requestFocus()
                            }

                            // Optional: dismiss keyboard after last box
                            if (index == otpValues.size - 1 && newValue.isNotEmpty()) {
                                focusManager.clearFocus()
                            }
                        }
                    },
                    modifier = Modifier
                        .width(70.dp)
                        .height(70.dp)
                        .border(
                            width = 1.dp,
                            color = Color(0x8A01366D),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .focusRequester(focusRequesters[index]),
                    shape = RoundedCornerShape(24.dp),
                    textStyle = TextStyle(
                        textAlign = TextAlign.Center,
                        fontSize = 24.sp
                    ),
                    singleLine = true
                )
            }

            // Auto-focus the first box when screen loads
            LaunchedEffect(Unit) {
                focusRequesters[0].requestFocus()
            }
        }

        Spacer(Modifier.height(24.dp))

        // 🔹 Verify Button
        TextButton(
            onClick = {
                val otpCode = otpValues.joinToString("")
                if (otpCode.length == 4) {
                    isVerifying = true
                    viewModel.verify(email, otpCode)
                }
            },
            enabled = !isVerifying
        ) {
            Text(if(isVerifying) "جارٍ التحقق..." else "تحقق")
        }

        Spacer(Modifier.height(24.dp))

        // 🔹 Timer
        Text(
            text = if (isResendEnabled)
                "يمكنك إعادة الإرسال الآن"
            else
                "إعادة الإرسال خلال $secondsLeft ثانية"
        )

        Spacer(Modifier.height(16.dp))

        // 🔹 Resend Button
        TextButton(
            onClick = {
                viewModel.resendOtp(email)
                secondsLeft = 30
                isResendEnabled = false
            },
            enabled = isResendEnabled
        ) {
            Text("إرسال مرة أخرى")
        }

        Spacer(Modifier.height(16.dp))
    }
}
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun OtpScreenPreview() {
    MaterialTheme {
        //OtpScreen()
    }
}
