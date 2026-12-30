package com.example.shieldup.ui.screens.auth.signup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shieldup.domain.model.LoginState
import com.example.shieldup.domain.usecase.SignUpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val signUpUseCase: SignUpUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<LoginState>(LoginState.Idle)
    val state: StateFlow<LoginState> = _state

    fun signUp(
        email: String,
        password: String,
        phone: String,
        countryCode: String,
        childAge: Int
    ) {
        viewModelScope.launch {
            try {
                _state.value = LoginState.Loading

                val user = signUpUseCase(
                    email,
                    password,
                    phone,
                    countryCode,
                    childAge
                )

                _state.value = LoginState.Success(user)

            } catch (e: Exception) {
                _state.value = LoginState.Error(e.message ?: "Error")
            }
        }
    }
}