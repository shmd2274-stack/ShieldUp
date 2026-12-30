package com.example.shieldup.ui.screens.auth.otp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shieldup.domain.usecase.GenerateEmailOtpUseCase
import com.example.shieldup.domain.usecase.SetOtpVerifiedUseCase
import com.example.shieldup.domain.usecase.VerifyEmailOtpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OtpViewModel @Inject constructor(
    private val verifyEmailOtpUseCase: VerifyEmailOtpUseCase,
    private val generateEmailOtpUseCase: GenerateEmailOtpUseCase,
    private val setOtpVerifiedUseCase: SetOtpVerifiedUseCase
) : ViewModel() {

    private val _otpState = MutableStateFlow<Boolean?>(null)
    val otpState: StateFlow<Boolean?> = _otpState

    fun verify(email: String, otp: String) {
        viewModelScope.launch {
            val result = verifyEmailOtpUseCase(email, otp)
            _otpState.value = result
        }
    }
    fun onOtpSuccess() {
        viewModelScope.launch {
            setOtpVerifiedUseCase(true)
        }
    }
    fun resendOtp(email: String) {
        viewModelScope.launch {
            generateEmailOtpUseCase(email)
        }
    }
}