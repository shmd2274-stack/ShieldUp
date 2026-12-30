package com.example.shieldup.domain.usecase

import com.example.shieldup.domain.repository.AuthRepository
import javax.inject.Inject

class SignUpUseCase @Inject constructor(
    private val repo: AuthRepository
) {
    suspend operator fun invoke(
        email: String,
        pass: String,
        phone: String,
        countryCode: String,
        childAge: Int
    ) = repo.signUpWithEmail(email, pass, phone, countryCode, childAge)
}