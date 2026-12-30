package com.example.shieldup.di

import android.content.Context
import com.example.shieldup.data.remote.ApiService
import com.example.shieldup.data.remote.ReportsApiService
import com.example.shieldup.data.repository.GameAnalysisRepository
import com.example.shieldup.data.repository.ReportsRepository
import com.example.shieldup.data.repository.TwilioSmsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideGameAnalysisRepository(
        @ApplicationContext context: Context,
        apiService: ApiService
    ): GameAnalysisRepository {
        return GameAnalysisRepository(context, apiService)
    }

    @Provides
    @Singleton
    fun provideReportsRepository(
        reportsApiService: ReportsApiService
    ): ReportsRepository {
        return ReportsRepository(reportsApiService)
    }

    @Provides
    @Singleton
    fun provideTwilioSmsRepository(): TwilioSmsRepository {
        return TwilioSmsRepository()
    }
}