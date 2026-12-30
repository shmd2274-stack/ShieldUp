package com.example.shieldup.domain.repository

import com.example.shieldup.domain.model.User

interface AuthRepository {
    suspend fun loginWithEmail(email: String, password: String): User
    suspend fun signUpWithEmail(email: String, password: String): User
    suspend fun generateAndSendEmailOtp(email: String)
    suspend fun verifyEmailOtp(email: String, otp: String): Boolean
    suspend fun signUpWithEmail(
        email: String,
        password: String,
        phone: String,
        countryCode: String,
        childAge: Int
    ): User

    suspend fun loginWithPhone(phone: String, password: String): User
    suspend fun resetPassword(email: String)
    fun logout()
    suspend fun updateUserProfile(
        uid: String,
        phone: String,
        countryCode: String,
        childAge: Int,
        language: String
    )

    suspend fun getUserProfile(uid: String): User
    fun getCurrentUserEmail(): String?
    fun getCurrentUserId(): String?
}