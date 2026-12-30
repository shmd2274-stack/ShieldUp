package com.example.shieldup.domain.usecase

import com.example.shieldup.domain.repository.AuthRepository
import javax.inject.Inject

class VerifyEmailOtpUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, otp: String): Boolean {
        return repository.verifyEmailOtp(email, otp) // الآن يشمل التحديث
    }
}