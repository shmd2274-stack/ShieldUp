// di/NetworkModule.kt
package com.example.shieldup.di

import com.example.shieldup.data.remote.ApiService
import com.example.shieldup.data.remote.ReportsApiService
import com.example.shieldup.data.remote.RetrofitClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideApiService(): ApiService {
        return RetrofitClient.aiInstance
    }

    @Provides
    @Singleton
    fun provideReportsApiService(): ReportsApiService {
        return RetrofitClient.reportsInstance
    }
}