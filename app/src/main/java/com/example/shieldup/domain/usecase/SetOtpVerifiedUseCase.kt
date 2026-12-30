package com.example.shieldup.domain.usecase

import com.example.shieldup.domain.repository.UserPrefsRepository
import javax.inject.Inject

class SetOtpVerifiedUseCase @Inject constructor(
    private val repo: UserPrefsRepository
) {
    suspend operator fun invoke(value: Boolean) =
        repo.setOtpVerified(value)
}

class GetOtpVerifiedUseCase @Inject constructor(
    private val repo: UserPrefsRepository
) {
    suspend operator fun invoke(): Boolean =
        repo.isOtpVerified()
}