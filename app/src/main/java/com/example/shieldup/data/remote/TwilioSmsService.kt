// data/remote/TwilioSmsService.kt
package com.example.shieldup.data.remote

import okhttp3.Credentials
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.Path

interface TwilioSmsService {

    @FormUrlEncoded
    @POST("2010-04-01/Accounts/{accountSid}/Messages.json")
    suspend fun sendSms(
        @Path("accountSid") accountSid: String,
        @Field("To") to: String,
        @Field("From") from: String,
        @Field("Body") body: String
    ): TwilioSmsResponse
}

// نموذج الرد من Twilio
data class TwilioSmsResponse(
    val sid: String,
    val status: String,
    val error_code: Int? = null,
    val error_message: String? = null,
    val to: String,
    val from: String,
    val body: String,
    val date_created: String
)