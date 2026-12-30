// data/repository/ReportsRepository.kt
package com.example.shieldup.data.repository

import com.example.shieldup.data.remote.*
import com.example.shieldup.domain.model.ClassificationLevel
import javax.inject.Inject

class ReportsRepository @Inject constructor(
    private val reportsApiService: ReportsApiService
) {

    /**
     * حفظ نتيجة تحليل لعبة في Reports API
     * @param userEmail بريد الأب (المستخدم)
     * @param appName اسم التطبيق/اللعبة
     * @param sessionId معرف الجلسة
     * @param riskLevel مستوى الخطورة
     * @param confidence نسبة الثقة
     * @param probabilities الاحتمالات من API التحليل
     */
    suspend fun savePrediction(
        userEmail: String,
        appName: String,
        sessionId: String,
        riskLevel: ClassificationLevel,
        confidence: Float,
        probabilities: com.example.shieldup.data.remote.Probabilities?
    ): Result<SavePredictionResponse> {
        return try {
            val request = SavePredictionRequest(
                user_email = userEmail.lowercase(),
                app_name = appName,
                session_id = sessionId,
                prediction = riskLevel.toApiRiskLevel(),  // "Low Risk", "Medium Risk", "High Risk"
                confidence = confidence,
                probabilities = probabilities?.toProbabilityMap()
                    ?: mapOf("Safe" to 0f, "Suspicious" to 0f, "Dangerous" to 0f)
            )
            val response = reportsApiService.savePrediction(request)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * جلب التقرير اليومي
     * @param userEmail بريد الأب
     * @param reportDate التاريخ (YYYY-MM-DD) أو null لليوم الحالي
     */
    suspend fun getDailyReport(
        userEmail: String,
        reportDate: String? = null
    ): Result<DailyReportResponse> {
        return try {
            val response = reportsApiService.getDailyReport(userEmail.lowercase(), reportDate)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * جلب التقرير الأسبوعي
     * @param userEmail بريد الأب
     * @param startDate تاريخ بداية الأسبوع (YYYY-MM-DD) أو null لآخر 7 أيام
     */
    suspend fun getWeeklyReport(
        userEmail: String,
        startDate: String? = null
    ): Result<WeeklyReportResponse> {
        return try {
            val response = reportsApiService.getWeeklyReport(userEmail.lowercase(), startDate)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * جلب قائمة التطبيقات المحفوظة للمستخدم
     */
    suspend fun getAppsList(userEmail: String): Result<AppsListResponse> {
        return try {
            val response = reportsApiService.getAppsList(userEmail.lowercase())
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}