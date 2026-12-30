package com.example.shieldup.ui.screens.auth.reset_password

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shieldup.domain.model.LoginState
import com.example.shieldup.domain.usecase.ResetPasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResetPasswordViewModel @Inject constructor(
    private val resetPasswordUseCase: ResetPasswordUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<LoginState>(LoginState.Idle)
    val state: StateFlow<LoginState> = _state

    fun resetPassword(email: String) {

        viewModelScope.launch {

            _state.value = LoginState.Loading

            try {

                resetPasswordUseCase(email)

                _state.value = LoginState.ResetEmailSent(email)

            } catch (e: Exception) {

                _state.value = LoginState.Error(
                    e.message ?: "Unknown error"
                )
            }
        }
    }
}