package com.example.shieldup.data.local

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import androidx.core.content.edit

class UserPrefsDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs =
        context.getSharedPreferences("shield_prefs", Context.MODE_PRIVATE)

    private val network_prefs =
        context.getSharedPreferences("network_stats", Context.MODE_PRIVATE)

    fun setOtpVerified(value: Boolean) {
        prefs.edit().putBoolean("otp_verified", value).apply()
    }

    fun isOtpVerified(): Boolean {
        return prefs.getBoolean("otp_verified", false)
    }

    fun saveGameRisk(packageName: String, riskLevel: String) {
        prefs.edit { putString("risk_$packageName", riskLevel) }
    }

    fun getGameRisk(packageName: String): String? {
        return prefs.getString("risk_$packageName", null)
    }

    fun setLastNotificationDate(packageName: String, date: Long) {
        prefs.edit { putLong("last_notification_$packageName", date) }
    }

    fun getLastNotificationDate(packageName: String): Long {
        return prefs.getLong("last_notification_$packageName", 0)
    }

    fun shouldSendDailyNotification(packageName: String): Boolean {
        val lastNotification = getLastNotificationDate(packageName)
        val oneDayMillis = 24 * 60 * 60 * 1000L
        return System.currentTimeMillis() - lastNotification >= oneDayMillis
    }
}