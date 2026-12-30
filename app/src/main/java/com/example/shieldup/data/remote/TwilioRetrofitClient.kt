// data/remote/TwilioRetrofitClient.kt
package com.example.shieldup.data.remote

import okhttp3.Credentials
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object TwilioRetrofitClient {

    private const val BASE_URL = "https://api.twilio.com/"

    // ⭐ Twilio credentials
    private const val TWILIO_ACCOUNT_SID = "REMOVED_SECRET"
    private const val TWILIO_AUTH_TOKEN = "REMOVED_SECRET"

    private class TwilioAuthInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            val authenticatedRequest = request.newBuilder()
                .header(
                    "Authorization",
                    Credentials.basic(TWILIO_ACCOUNT_SID, TWILIO_AUTH_TOKEN)
                )
                .build()
            return chain.proceed(authenticatedRequest)
        }
    }

    val instance: TwilioSmsService by lazy {
        val client = OkHttpClient.Builder()
            .addInterceptor(TwilioAuthInterceptor())
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TwilioSmsService::class.java)
    }
}