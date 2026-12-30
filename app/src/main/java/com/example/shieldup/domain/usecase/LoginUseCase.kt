package com.example.shieldup.domain.usecase

import com.example.shieldup.domain.model.User
import com.example.shieldup.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): User {
        if (email.isBlank() || password.isBlank()) {
            throw Exception("Email and password cannot be empty")
        }
        return repository.loginWithEmail(email, password)
    }
}