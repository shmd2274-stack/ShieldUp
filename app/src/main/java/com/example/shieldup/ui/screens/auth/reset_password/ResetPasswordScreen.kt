package com.example.shieldup.ui.screens.auth.reset_password

import android.util.Patterns
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.shieldup.R
import com.example.shieldup.domain.model.LoginState
import com.example.shieldup.ui.components.AppButton
import com.example.shieldup.ui.components.AppTextField
import com.example.shieldup.ui.components.TopBarState
import com.example.shieldup.ui.components.TopBarUiState
import com.example.shieldup.ui.theme.DINNextArabic
import com.example.shieldup.ui.theme.PrimaryText
@Composable
fun ResetPasswordScreen(
    navController: NavHostController
) {

    val viewModel: ResetPasswordViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()

    var email by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        TopBarState.update(
            TopBarUiState(
                showLogo = true,
                showBack = true
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(100.dp))

        Text(
            text = "إعادة تعيين كلمة المرور",
            fontFamily = DINNextArabic,
            fontWeight = FontWeight.Bold,
            color = PrimaryText,
            fontSize = 26.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "أدخل بريدك الإلكتروني",
            color = PrimaryText
        )

        Spacer(modifier = Modifier.height(20.dp))

        AppTextField(
            value = email,
            onValueChange = {

                email = it

                emailError = when {
                    it.isBlank() -> "البريد الإلكتروني مطلوب"
                    !Patterns.EMAIL_ADDRESS.matcher(it).matches() ->
                        "البريد الإلكتروني غير صالح"
                    else -> ""
                }

            },
            label = R.string.email,
            isError = emailError.isNotEmpty(),
            errorMessage = emailError
        )

        Spacer(modifier = Modifier.height(40.dp))

        fun validateForm(): Boolean {

            emailError = when {
                email.isBlank() -> "البريد الإلكتروني مطلوب"
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                    "البريد الإلكتروني غير صالح"
                else -> ""
            }

            return emailError.isEmpty()
        }

        AppButton(
            text = "متابعة",
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(255.dp)
                .height(60.dp),
            enabled = state !is LoginState.Loading,
            onClick = {

                if (validateForm()) {
                    viewModel.resetPassword(email)
                }

            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        when(state) {

            LoginState.Loading -> {
                CircularProgressIndicator()
            }

            is LoginState.ResetEmailSent -> {
                Text(
                    text = "تم إرسال رابط إعادة تعيين كلمة المرور إلى بريدك الإلكتروني",
                    color = PrimaryText
                )
            }

            is LoginState.Error -> {
                Text(
                    text = (state as LoginState.Error).message,
                    color = Color.Red
                )
            }

            else -> {}
        }
    }
    LaunchedEffect(state) {

        if (state is LoginState.ResetEmailSent) {

            navController.popBackStack()

        }

    }
}