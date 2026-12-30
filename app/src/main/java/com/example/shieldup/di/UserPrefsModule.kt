package com.example.shieldup.di

import com.example.shieldup.data.repository.UserPrefsRepositoryImpl
import com.example.shieldup.domain.repository.UserPrefsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class UserPrefsModule {

    @Binds
    abstract fun bindUserPrefsRepository(
        impl: UserPrefsRepositoryImpl
    ): UserPrefsRepository
}