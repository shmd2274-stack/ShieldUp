package com.example.shieldup.domain.usecase

import com.example.shieldup.domain.model.User
import com.example.shieldup.domain.repository.AuthRepository
import javax.inject.Inject

class GetProfileUseCase @Inject constructor(
    private val repo: AuthRepository
) {

    suspend operator fun invoke(uid: String): User {
        return repo.getUserProfile(uid)
    }

}