package com.example.shieldup.data.repository

import com.example.shieldup.data.local.UserPrefsDataSource
import com.example.shieldup.domain.repository.UserPrefsRepository
import javax.inject.Inject

class UserPrefsRepositoryImpl @Inject constructor(
    private val dataSource: UserPrefsDataSource
) : UserPrefsRepository {

    override suspend fun setOtpVerified(value: Boolean) {
        dataSource.setOtpVerified(value)
    }

    override suspend fun isOtpVerified(): Boolean {
        return dataSource.isOtpVerified()
    }

    override suspend fun saveGameRisk(packageName: String, riskLevel: String) {
        dataSource.saveGameRisk(packageName, riskLevel)
    }

    override suspend fun getGameRisk(packageName: String): String? {
        return dataSource.getGameRisk(packageName)
    }

    override suspend fun setLastNotificationDate(packageName: String, date: Long) {
        dataSource.setLastNotificationDate(packageName, date)
    }

    override suspend fun getLastNotificationDate(packageName: String): Long {
        return dataSource.getLastNotificationDate(packageName)
    }

    override suspend fun shouldSendDailyNotification(packageName: String): Boolean {
        return dataSource.shouldSendDailyNotification(packageName)
    }
}