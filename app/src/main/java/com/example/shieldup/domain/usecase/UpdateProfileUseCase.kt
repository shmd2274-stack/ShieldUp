package com.example.shieldup.domain.usecase

import com.example.shieldup.domain.repository.AuthRepository
import javax.inject.Inject

class UpdateProfileUseCase @Inject constructor(
    private val repo: AuthRepository
) {

    suspend operator fun invoke(
        uid: String,
        phone: String,
        countryCode: String,
        childAge: Int,
        language: String
    ) {
        repo.updateUserProfile(uid, phone, countryCode, childAge, language)
    }

}