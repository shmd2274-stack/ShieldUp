package com.example.shieldup.ui.screens.auth.login

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.shieldup.R
import com.example.shieldup.domain.repository.AuthRepository
import com.example.shieldup.data.repository.FirebaseAuthRepository
import com.example.shieldup.domain.model.LoginState
import com.example.shieldup.navigation.Screen
import com.example.shieldup.ui.components.AppButton
import com.example.shieldup.ui.components.AppTextField
import com.example.shieldup.ui.components.TopBarState
import com.example.shieldup.ui.components.TopBarUiState
import com.example.shieldup.ui.theme.DINNextArabic
import com.example.shieldup.ui.theme.LoginSmallTextStyle
import com.example.shieldup.ui.theme.PrimaryBlue
import com.example.shieldup.ui.theme.PrimaryText

@Composable
fun LoginScreen(
    navController: NavHostController
    ) {
    val viewModel: LoginViewModel = hiltViewModel()

    val loginState by viewModel.loginState.collectAsState()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(false) }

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

        Text(
            text = stringResource(id = R.string.welcome_back),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Start),
            fontFamily = DINNextArabic,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            fontSize = 28.sp,
            lineHeight = 40.sp,
            textAlign = TextAlign.Start,
            color = PrimaryText
        )
        Spacer(modifier = Modifier.height(24.dp))
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(id = R.string.sign_in),
            fontFamily = DINNextArabic,
            fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
            fontSize = 22.sp,
            lineHeight = 32.sp,
            textAlign = TextAlign.Center,
            color = PrimaryText
        )

        Spacer(modifier = Modifier.height(32.dp))

        AppTextField(
            value = email,
            onValueChange = { email = it },
            label = R.string.email
        )

        Spacer(modifier = Modifier.height(16.dp))

        AppTextField(
            value = password,
            onValueChange = { password = it },
            label = R.string.password,
            visualTransformation =
            if (passwordVisible) VisualTransformation.None
            else PasswordVisualTransformation(),
            trailingIcon = painterResource(R.drawable.password_eye),
            onTrailingClick = { passwordVisible = !passwordVisible }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            // نسيت كلمة المرور
            Text(
                text = stringResource(id = R.string.forget_password),
                style = LoginSmallTextStyle,
                color = PrimaryBlue,
                modifier = Modifier.clickable {
                    navController.navigate(Screen.ResetPassword.route)
                }
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.remember_me),
                    color = PrimaryBlue,
                    style = LoginSmallTextStyle
                )
                Checkbox(
                    checked = rememberMe,
                    onCheckedChange = { rememberMe = it }
                )
            }
        }

        Spacer(modifier = Modifier.height(44.dp))


        AppButton(
            text = stringResource(id = R.string.enter),
            enabled = loginState !is LoginState.Loading,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(255.dp)
                .height(60.dp),
            onClick = {
                viewModel.email = email
                viewModel.password = password
                viewModel.loginWithEmail()
            }
        )


        Spacer(Modifier.height(16.dp))

        LaunchedEffect(loginState) {
            when (loginState) {
                is LoginState.OtpSent -> {
                    val sentEmail = (loginState as LoginState.OtpSent).email

                    navController.navigate(
                        Screen.Otp.createRoute(sentEmail)
                    ) {
                        popUpTo(Screen.Login.route)
                    }
                }

                is LoginState.Success -> {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }

                else -> {}
            }
        }

        when(loginState) {
            is LoginState.Loading -> CircularProgressIndicator()
            is LoginState.Error -> Text(
                text = (loginState as LoginState.Error).message,
                color = Color.Red
            )
            else -> {}
        }
        Spacer(Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                stringResource(id = R.string.dont_have_acc),
                color = Color.LightGray,
                style = LoginSmallTextStyle
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                stringResource(id = R.string.create_acc),
                color = PrimaryBlue,
                style = LoginSmallTextStyle,
                modifier = Modifier.clickable {
                    navController.navigate(Screen.SignUp.route)
                }
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    val navController = rememberNavController()

    LoginScreen(navController = navController)
}