package com.example.shieldup.data.repository

import android.util.Log
import com.example.shieldup.data.remote.TwilioRetrofitClient
import com.example.shieldup.data.remote.TwilioSmsResponse
import com.example.shieldup.domain.model.ClassificationLevel
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TwilioSmsRepository @Inject constructor() {

    companion object {
        private const val TAG = "TwilioSmsRepo"
        // ⭐ Twilio credentials (ضعها هنا مؤقتاً للتجربة)
        private const val TWILIO_ACCOUNT_SID = "REMOVED_SECRET"
        private const val TWILIO_AUTH_TOKEN = "REMOVED_SECRET"
        private const val TWILIO_PHONE_NUMBER = "REMOVED_SECRET"
    }

    private val twilioService = TwilioRetrofitClient.instance

    suspend fun sendSms(
        to: String,
        body: String
    ): Result<TwilioSmsResponse> {
        return try {
            Log.d(TAG, "========== SENDING SMS ==========")
            Log.d(TAG, "To: $to")
            Log.d(TAG, "From: $TWILIO_PHONE_NUMBER")
            Log.d(TAG, "Body: $body")

            // تحقق من صحة رقم الهاتف
            if (!to.matches(Regex("^\\+[1-9][0-9]{7,14}\$"))) {
                Log.e(TAG, "❌ Invalid phone number format: $to")
                return Result.failure(
                    IllegalArgumentException("Invalid phone number format. Use E.164 format with '+', e.g., +201018870032")
                )
            }

            val response = twilioService.sendSms(
                accountSid = TWILIO_ACCOUNT_SID,
                to = to,
                from = TWILIO_PHONE_NUMBER,
                body = body
            )

            Log.d(TAG, "Response: $response")

            if (response.error_code != null && response.error_code != 0) {
                Log.e(TAG, "❌ Twilio error: ${response.error_message} (Code: ${response.error_code})")
                Result.failure(Exception("Twilio error: ${response.error_message}"))
            } else {
                Log.d(TAG, "✅ SMS sent successfully!")
                Log.d(TAG, "   Message SID: ${response.sid}")
                Log.d(TAG, "   Status: ${response.status}")
                Result.success(response)
            }

        } catch (e: Exception) {
            Log.e(TAG, "❌ Exception: ${e.message}")
            e.printStackTrace()
            Result.failure(e)
        }
    }

    fun createRiskChangeMessage(
        appName: String,
        oldRisk: String,
        newRisk: ClassificationLevel
    ): String {
        val riskLevelArabic = when (newRisk) {
            ClassificationLevel.LOW -> "منخفض"
            ClassificationLevel.MEDIUM -> "متوسط"
            ClassificationLevel.HIGH -> "مرتفع"
        }

        val oldRiskArabic = when (oldRisk) {
            "LOW", "Low Risk" -> "منخفض"
            "MEDIUM", "Medium Risk" -> "متوسط"
            "HIGH", "High Risk" -> "مرتفع"
            else -> oldRisk
        }

        return "🔒 تنبيه ShieldUP: تغير مستوى خطورة التطبيق '$appName' من '$oldRiskArabic' إلى '$riskLevelArabic'. يرجى فتح التطبيق للمزيد من التفاصيل."
    }

    fun formatToE164(countryCode: String?, phone: String): String? {
        Log.d(TAG, "Formatting: countryCode=$countryCode, phone=$phone")

        if (countryCode.isNullOrBlank()) {
            Log.e(TAG, "Country code is null or blank")
            return null
        }

        // تنظيف countryCode
        var cleanCountryCode = countryCode.trim()
        if (cleanCountryCode.startsWith("+")) {
            cleanCountryCode = cleanCountryCode.substring(1)
        } else if (cleanCountryCode.startsWith("00")) {
            cleanCountryCode = cleanCountryCode.substring(2)
        }

        // تنظيف رقم الهاتف (إزالة أي شيء غير أرقام)
        val cleanPhone = phone.replace(Regex("[^0-9]"), "")

        // إزالة صفر البداية إذا كان موجوداً
        val finalPhone = cleanPhone.trimStart('0')

        val formatted = "+$cleanCountryCode$finalPhone"
        Log.d(TAG, "Formatted number: $formatted")

        return if (finalPhone.length >= 9) {
            formatted
        } else {
            Log.e(TAG, "Phone number too short: ${finalPhone.length} digits")
            null
        }
    }
}