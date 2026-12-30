package com.example.shieldup.di

import android.content.Context
import com.example.shieldup.ai.data.GameSafetyChecker
import com.example.shieldup.data.remote.ApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object GameSafetyCheckerModule {

    @Provides
    @Singleton
    fun provideGameSafetyChecker(
        @ApplicationContext context: Context,
        apiService: ApiService
    ): GameSafetyChecker {
        return GameSafetyChecker(context, apiService)
    }
}