package com.example.shieldup.domain.usecase

import com.example.shieldup.domain.repository.AuthRepository
import javax.inject.Inject

class GenerateEmailOtpUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String) {
        repository.generateAndSendEmailOtp(email)
    }
}