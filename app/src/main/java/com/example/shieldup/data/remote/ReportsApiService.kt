package com.example.shieldup.data.remote

import retrofit2.http.*

interface ReportsApiService {

    // ⭐ حفظ prediction (مطابق لـ POST /store/prediction)
    @POST("store/prediction")
    suspend fun savePrediction(
        @Body request: SavePredictionRequest
    ): SavePredictionResponse

    // ⭐ تقرير يومي (مطابق لـ GET /reports/daily)
    @GET("reports/daily")
    suspend fun getDailyReport(
        @Query("user_email") userEmail: String,
        @Query("report_date") reportDate: String? = null  // YYYY-MM-DD
    ): DailyReportResponse

    // ⭐ تقرير أسبوعي (مطابق لـ GET /reports/weekly)
    @GET("reports/weekly")
    suspend fun getWeeklyReport(
        @Query("user_email") userEmail: String,
        @Query("start") startDate: String? = null  // YYYY-MM-DD
    ): WeeklyReportResponse

    // ⭐ قائمة التطبيقات (مطابق لـ GET /reports/apps)
    @GET("reports/apps")
    suspend fun getAppsList(
        @Query("user_email") userEmail: String
    ): AppsListResponse
}