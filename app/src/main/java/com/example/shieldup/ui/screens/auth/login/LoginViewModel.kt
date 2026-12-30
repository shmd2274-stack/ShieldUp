package com.example.shieldup.ui.screens.auth.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shieldup.domain.repository.AuthRepository
import com.example.shieldup.domain.model.LoginState
import com.example.shieldup.domain.usecase.GenerateEmailOtpUseCase
import com.example.shieldup.domain.usecase.LoginUseCase
import com.example.shieldup.domain.usecase.LoginWithPhoneUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val loginWithPhoneUseCase: LoginWithPhoneUseCase,
    private val generateEmailOtpUseCase: GenerateEmailOtpUseCase
) : ViewModel(){

    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var phone by mutableStateOf("")

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState

    fun loginWithEmail() {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            try {
                val user = loginUseCase(email, password)

                generateEmailOtpUseCase(user.email!!)

                _loginState.value = LoginState.OtpSent(user.email!!)

            } catch (e: Exception) {
                _loginState.value = LoginState.Error(e.message ?: "")
            }
        }
    }

}
