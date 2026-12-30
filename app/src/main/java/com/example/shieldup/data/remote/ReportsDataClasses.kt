// data/remote/ReportsDataClasses.kt
package com.example.shieldup.data.remote

import com.example.shieldup.domain.model.ClassificationLevel

// طلب حفظ prediction (مطابق لـ PredictionIn في FastAPI)
data class SavePredictionRequest(
    val user_email: String,      // ⭐ بريد الأب (مطلوب)
    val app_name: String,        // اسم اللعبة
    val session_id: String,      // معرف الجلسة (packageName + timestamp)
    val prediction: String,      // "Low Risk", "Medium Risk", "High Risk"
    val confidence: Float,
    val probabilities: Map<String, Float>  // {"Safe": 0.03, "Suspicious": 0.06, "Dangerous": 0.91}
)

// استجابة حفظ prediction
data class SavePredictionResponse(
    val status: String,
    val user_email: String,
    val app_name: String,
    val prediction: String
)

// ─────────────────────────────────────────────
// تقرير يومي (مطابق لـ DailyReport)
// ─────────────────────────────────────────────
data class DailyReportResponse(
    val date: String,
    val overall_risk_level: String,  // "منخفض", "متوسط", "مرتفع"
    val most_dangerous_app: String?,
    val safest_app: String?,
    val apps: List<DailyAppSummary>
)

data class DailyAppSummary(
    val app_name: String,
    val total_sessions: Int,
    val highest_risk: String,        // "Low Risk", "Medium Risk", "High Risk"
    val avg_confidence: Float,
    val risk_counts: RiskCounts
)

data class RiskCounts(
    val LowRisk: Int = 0,
    val MediumRisk: Int = 0,
    val HighRisk: Int = 0
)

// ─────────────────────────────────────────────
// تقرير أسبوعي (مطابق لـ WeeklyReport)
// ─────────────────────────────────────────────
data class WeeklyReportResponse(
    val week_start: String,
    val week_end: String,
    val most_dangerous_app: String?,
    val apps: List<WeeklyAppSummary>
)

data class WeeklyAppSummary(
    val app_name: String,
    val peak_risk_day: String,
    val peak_risk: String,
    val avg_confidence: Float,
    val daily_risks: Map<String, String>  // {"2025-01-01": "High Risk", ...}
)

// ─────────────────────────────────────────────
// قائمة التطبيقات
// ─────────────────────────────────────────────
data class AppsListResponse(
    val user_email: String,
    val apps: List<String>
)

// ⭐ دالة مساعدة لتحويل Probabilities من API التحليل
fun com.example.shieldup.data.remote.Probabilities.toProbabilityMap(): Map<String, Float> {
    return mapOf(
        "Safe" to this.safe,
        "Suspicious" to this.suspicious,
        "Dangerous" to this.dangerous
    )
}

// ⭐ دالة لتحويل ClassificationLevel إلى نص الـ API
fun ClassificationLevel.toApiRiskLevel(): String {
    return when (this) {
        ClassificationLevel.LOW -> "Low Risk"
        ClassificationLevel.MEDIUM -> "Medium Risk"
        ClassificationLevel.HIGH -> "High Risk"
    }
}