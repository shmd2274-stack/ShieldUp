package com.example.shieldup.domain.repository

interface UserPrefsRepository {
    suspend fun setOtpVerified(value: Boolean)
    suspend fun isOtpVerified(): Boolean

    suspend fun saveGameRisk(packageName: String, riskLevel: String)
    suspend fun getGameRisk(packageName: String): String?

    suspend fun setLastNotificationDate(packageName: String, date: Long)
    suspend fun getLastNotificationDate(packageName: String): Long
    suspend fun shouldSendDailyNotification(packageName: String): Boolean
}