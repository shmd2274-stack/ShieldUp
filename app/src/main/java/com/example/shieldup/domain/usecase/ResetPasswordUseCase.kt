package com.example.shieldup.domain.usecase

import com.example.shieldup.domain.repository.AuthRepository
import javax.inject.Inject

class ResetPasswordUseCase @Inject constructor(
    private val repository: AuthRepository
) {

    suspend operator fun invoke(email: String) {

        if (email.isBlank()) {
            throw Exception("Email cannot be empty")
        }

        repository.resetPassword(email)
    }
}