package com.example.shieldup.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val AI_BASE_URL =
        "https://shieldup-ai-v2-production.up.railway.app/"
    private const val REPORTS_BASE_URL =
        "https://shieldup-reports-v2-production.up.railway.app/"
    val aiInstance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(AI_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
    val reportsInstance: ReportsApiService by lazy {
        Retrofit.Builder()
            .baseUrl(REPORTS_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ReportsApiService::class.java)

    }
}