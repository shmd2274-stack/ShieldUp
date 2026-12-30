package com.example.shieldup.domain.usecase

import com.example.shieldup.domain.model.User
import com.example.shieldup.domain.repository.AuthRepository
import javax.inject.Inject

class LoginWithPhoneUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(phone: String, password: String): User {

        if (phone.isBlank() || password.isBlank())
            throw Exception("Phone and password cannot be empty")

        return repository.loginWithPhone(phone, password)
    }
}