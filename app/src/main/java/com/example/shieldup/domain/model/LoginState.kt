package com.example.shieldup.domain.model

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class OtpSent(val email: String) : LoginState()
    data class ResetEmailSent(val email: String) : LoginState()
    data class Success(val user: User?) : LoginState()
    data class Error(val message: String) : LoginState()
}