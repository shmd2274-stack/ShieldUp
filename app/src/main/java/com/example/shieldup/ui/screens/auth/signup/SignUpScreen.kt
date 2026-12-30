package com.example.shieldup.ui.screens.auth.signup

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.shieldup.R
import com.example.shieldup.domain.model.LoginState
import com.example.shieldup.ui.components.AppButton
import com.example.shieldup.ui.components.AppTextField
import com.example.shieldup.ui.components.CountryCodePicker
import com.example.shieldup.ui.theme.DINNextArabic
import com.example.shieldup.ui.theme.PrimaryText
import com.example.shieldup.utils.showChildAgePicker
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.LaunchedEffect
import com.example.shieldup.ui.components.TopBarState
import com.example.shieldup.ui.components.TopBarUiState
import com.example.shieldup.utils.isValidPhone

@Composable
fun SignUpScreen(
    navController: NavHostController
    ) {
    val viewModel: SignUpViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()
    var countryCode by remember { mutableStateOf("+966") }

    val context = LocalContext.current

    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var childAge by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }


    var emailError by remember { mutableStateOf("") }
    var phoneError by remember { mutableStateOf("") }
    var childAgeError by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }
    var confirmError by remember { mutableStateOf("") }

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
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 🔹 Title
        Text(
            text = "إنشاء حساب جديد",
            fontFamily = DINNextArabic,
            fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
            fontSize = 32.sp,
            lineHeight = 32.sp,
            textAlign = TextAlign.Center,
            color = PrimaryText
        )

        Spacer(Modifier.height(32.dp))

        // 🔹 Email
        AppTextField(
            value = email,
            onValueChange = {
                email = it
                emailError = if (it.isBlank()) {
                    "البريد الإلكتروني مطلوب"
                } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(it).matches()) {
                    "البريد الإلكتروني غير صالح"
                } else ""
            },
            label = R.string.email,
            isError = emailError.isNotEmpty(),
            errorMessage = emailError
        )

        Spacer(Modifier.height(16.dp))

        // 🔹 Phone + Country Code
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically) {

            AppTextField(
                value = phone,
                onValueChange = {
                    phone = it
                    phoneError = if (it.isBlank()) {
                        "رقم الهاتف مطلوب"
                    } else if (!isValidPhone(countryCode, phone)) {
                        "رقم الهاتف غير صالح"
                    } else ""
                },
                label = R.string.phone,
                isError = phoneError.isNotEmpty(),
                errorMessage = phoneError,
                modifier = Modifier.width(260.dp),
            )

            Spacer(Modifier.width(8.dp))

            CountryCodePicker(
                selectedCode = countryCode,
                onCodeSelected = { countryCode = it }
            )


        }

        Spacer(Modifier.height(16.dp))

        // 🔹 Child Age + Image
        AppTextField(
            value = childAge,
            onValueChange = {},
            label = R.string.child_age,
            readOnly = true,
            enabled = false,
            isError = childAgeError.isNotEmpty(),
            errorMessage = childAgeError,
            trailingIcon = painterResource(R.drawable.child_result),
            onTrailingClick = {
                showChildAgePicker(context) { age ->
                    childAge = "$age"

                    childAgeError = if (age !in 4..10) {
                        "العمر لازم يكون بين 4 و 10 سنوات"
                    } else ""
                }
            },
            onFieldClick = {
                showChildAgePicker(context) { age ->
                    childAge = "$age"

                    childAgeError = if (age !in 4..10) {
                        "العمر لازم يكون بين 4 و 10 سنوات"
                    } else ""
                }
            }
        )

        Spacer(Modifier.height(16.dp))

        // 🔹 Password
        AppTextField(
            value = password,
            onValueChange = {
                password = it
                passwordError = if (it.length < 6) {
                    "كلمة المرور يجب أن تكون 6 أحرف على الأقل"
                } else ""
                confirmError = if (confirmPassword.isNotEmpty() && confirmPassword != it) {
                    "كلمة المرور غير متطابقة"
                } else ""
            },
            label = R.string.password,
            visualTransformation = if (passVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = painterResource(R.drawable.password_eye),
            onTrailingClick = { passVisible = !passVisible },
            isError = passwordError.isNotEmpty(),
            errorMessage = passwordError
        )

        Spacer(Modifier.height(16.dp))

        // 🔹 Confirm Password
        AppTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                confirmError = if (it != password) "كلمة المرور غير متطابقة" else ""
            },
            label = R.string.confirm_password,
            visualTransformation = if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = painterResource(R.drawable.password_eye),
            onTrailingClick = { confirmVisible = !confirmVisible },
            isError = confirmError.isNotEmpty(),
            errorMessage = confirmError
        )

        Spacer(Modifier.height(32.dp))


        // validation form ***********
        fun validateForm(): Boolean {
            emailError = when {
                email.isBlank() -> "البريد الإلكتروني مطلوب"
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                    "البريد الإلكتروني غير صالح"
                else -> ""
            }

            phoneError = when {
                phone.isBlank() -> "رقم الهاتف مطلوب"
                !isValidPhone(countryCode, phone) -> "رقم الهاتف غير صحيح"
                else -> ""
            }

            childAgeError = when {
                childAge.isBlank() -> "عمر الطفل مطلوب"
                childAge.toInt() !in 4..10 -> "العمر لازم يكون بين 4 و 10 سنوات"
                else -> ""
            }

            passwordError =
                if (password.length < 6)
                    "كلمة المرور يجب أن تكون 6 أحرف على الأقل"
                else ""

            confirmError =
                if (confirmPassword != password)
                    "كلمة المرور غير متطابقة"
                else ""

            return emailError.isEmpty()
                    && phoneError.isEmpty()
                    && childAgeError.isEmpty()
                    && passwordError.isEmpty()
                    && confirmError.isEmpty()
        }
        // 🔹 Register Button
        AppButton(
            text = stringResource(id = R.string.register),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(255.dp)
                .height(60.dp),
            onClick = {
                if (validateForm()) {
                    viewModel.signUp(
                        email = email,
                        password = password,
                        phone = phone,
                        countryCode = countryCode,
                        childAge = childAge.toInt()
                    )
                } else {
                    Toast.makeText(context, "يرجى تصحيح الأخطاء", Toast.LENGTH_SHORT).show()
                }
            }
        )
        when(state) {
            is LoginState.Loading -> CircularProgressIndicator()
            is LoginState.Success -> Text("Account Created 🎉")
            is LoginState.Error -> Text((state as LoginState.Error).message)
            else -> {}
        }

    }
}



@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SignUpPreview() {
    val nav = rememberNavController()
    SignUpScreen(nav)
}