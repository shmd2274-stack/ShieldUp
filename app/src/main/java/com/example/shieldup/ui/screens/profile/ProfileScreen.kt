package com.example.shieldup.ui.screens.profile

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.shieldup.R
import com.example.shieldup.domain.model.LoginState
import com.example.shieldup.navigation.Screen
import com.example.shieldup.ui.components.AppButton
import com.example.shieldup.ui.components.CountryCodePicker
import com.example.shieldup.ui.components.ProfileTextField
import com.example.shieldup.ui.components.TopBarState
import com.example.shieldup.ui.components.TopBarUiState
import com.example.shieldup.ui.theme.DINNextArabic
import com.example.shieldup.ui.theme.LoginSmallTextStyle
import com.example.shieldup.ui.theme.PrimaryBlue
import com.example.shieldup.ui.theme.PrimaryText
import com.example.shieldup.utils.isValidPhone
import com.example.shieldup.utils.showChildAgePicker
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavHostController,
    onLogout: () -> Unit,
    onCustomerSupport: () -> Unit
) {
    LaunchedEffect(Unit) {
        TopBarState.update(
            TopBarUiState(
                showLogo = true,
                icon = R.drawable.person_support_icon,
                onIconClick = onCustomerSupport
            )
        )
    }

    val viewModel: ProfileViewModel = hiltViewModel()
    val profile by viewModel.profile.collectAsState()
    val state by viewModel.state.collectAsState()
    LaunchedEffect(Unit) {

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        viewModel.loadProfile(uid)

    }

    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var childAge by remember { mutableStateOf("") }
    var language by remember { mutableStateOf("") }
    var countryCode by remember { mutableStateOf("+966") }
    var expanded by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf("") }
    var phoneError by remember { mutableStateOf("") }
    var childAgeError by remember { mutableStateOf("") }

    val languages = listOf(
        "العربية",
        "English"
    )

    LaunchedEffect(profile) {
        countryCode = profile.countryCode ?: ""
    }

    val context = LocalContext.current

    when (state) {

        is LoginState.Loading -> {

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                androidx.compose.material3.CircularProgressIndicator()
            }

        }

        else -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(PaddingValues(start = 24.dp, end = 24.dp, top = 0.dp, bottom = 150.dp))
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.Start
            ) {

                Text(
                    text = stringResource(R.string.personal_profile),
                    fontFamily = DINNextArabic,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    lineHeight = 32.sp,
                    textAlign = TextAlign.Center,
                    color = PrimaryText,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(24.dp))
                ProfileText(
                    text = stringResource(R.string.email),
                    modifier = Modifier.align(Alignment.Start)
                        .padding(horizontal = 15.dp)
                )

                Spacer(Modifier.height(10.dp))

                ProfileTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = when {
                            it.isBlank() -> "البريد الإلكتروني مطلوب"
                            !android.util.Patterns.EMAIL_ADDRESS.matcher(it).matches() ->
                                "البريد الإلكتروني غير صالح"
                            else -> ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = profile.email ?: ""
                )
                if (emailError.isNotEmpty()) {
                    Text(
                        text = emailError,
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }

                Spacer(Modifier.height(10.dp))

                ProfileText(
                    text = stringResource(R.string.phone_number),
                    modifier = Modifier.align(Alignment.Start)
                        .padding(horizontal = 15.dp)
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    ProfileTextField(
                        value = phone,
                        onValueChange = {
                            phone = it
                            phoneError = when {
                                it.isBlank() -> "رقم الهاتف مطلوب"
                                !isValidPhone(countryCode, it) -> "رقم الهاتف غير صحيح"
                                else -> ""
                            }
                        },
                        placeholder = profile.phone ?: "",
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(2f)
                    )

                    Spacer(Modifier.width(8.dp))

                    CountryCodePicker(
                        selectedCode = countryCode,
                        onCodeSelected = { countryCode = it },
                        arrowDownColor = Color.LightGray,
                        modifier = Modifier.weight(0.8f)
                    )
                }
                if (phoneError.isNotEmpty()) {
                    Text(
                        text = phoneError,
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }

                Spacer(Modifier.height(10.dp))
                ProfileText(
                    text = stringResource(R.string.child_age),
                    modifier = Modifier.align(Alignment.Start)
                        .padding(horizontal = 15.dp)
                )

                Spacer(Modifier.height(10.dp))

                ProfileTextField(
                    value = childAge,
                    onValueChange = {},
                    placeholder = "${profile.childAge}",
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.child_result),
                            contentDescription = null,
                            tint = Color.LightGray,
                            modifier = Modifier.clickable {
                                showChildAgePicker(context) {
                                    childAge = "$it"

                                    childAgeError = if (it !in 4..10) {
                                        "العمر لازم يكون بين 4 و 10 سنوات"
                                    } else ""
                                }
                            }
                        )
                    }
                )
                if (childAgeError.isNotEmpty()) {
                    Text(
                        text = childAgeError,
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }

                Spacer(Modifier.height(10.dp))

                ProfileText(
                    text = stringResource(R.string.language),
                    modifier = Modifier.align(Alignment.Start)
                        .padding(horizontal = 15.dp)
                )

                Spacer(Modifier.height(10.dp))

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {

                    ProfileTextField(
                        value = language,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        placeholder = "العربيه",
                        trailingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.arrow_down),
                                tint = Color.LightGray,
                                contentDescription = null
                            )
                        }
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {

                        languages.forEach { lang ->

                            DropdownMenuItem(
                                text = { Text(lang) },
                                onClick = {
                                    language = lang
                                    expanded = false
                                }
                            )

                        }
                    }
                }

                Spacer(Modifier.height(32.dp))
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

                    return emailError.isEmpty()
                            && phoneError.isEmpty()
                            && childAgeError.isEmpty()
                }

                AppButton(
                    text = "حفظ التغيرات",
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(255.dp)
                        .height(60.dp),
                    onClick = {

                        if (validateForm()) {

                            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@AppButton

                            viewModel.updateProfile(
                                uid,
                                phone,
                                countryCode,
                                childAge.toInt(),
                                language
                            )

                        } else {
                            Toast.makeText(context,"يرجى تصحيح الأخطاء",Toast.LENGTH_SHORT).show()
                        }
                    }
                )

                Spacer(Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clickable {
                            viewModel.logout()
                            onLogout()
                        }
                        .padding(4.dp) // optional: مساحة للتفاعل أفضل
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.exit_icon),
                        contentDescription = "Email Icon",
                        modifier = Modifier.size(20.dp),
                        tint = PrimaryBlue
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        stringResource(id = R.string.logout),
                        color = PrimaryBlue,
                        style = LoginSmallTextStyle
                    )


                }

            }
        }
    }
}

@Composable
fun ProfileText(
    text : String,
    modifier: Modifier
){
    Text(
        text = text,
        fontWeight = FontWeight.Medium,
        color = PrimaryText,
        modifier = modifier
    )
}