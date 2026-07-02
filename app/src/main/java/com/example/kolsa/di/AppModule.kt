package com.example.kolsa.di

import com.example.kolsa.data.api.ApiClient
import com.example.kolsa.data.repository.WorkoutRepositoryImpl
import com.example.kolsa.domain.repository.WorkoutRepository
import com.example.kolsa.domain.usecases.FilterWorkoutsUseCase
import com.example.kolsa.domain.usecases.GetVideoUseCase
import com.example.kolsa.domain.usecases.GetWorkoutsUseCase

object AppModule {

    fun provideWorkoutRepository(): WorkoutRepository {
        return WorkoutRepositoryImpl(ApiClient.apiService)
    }

    fun provideGetWorkoutsUseCase(): GetWorkoutsUseCase {
        return GetWorkoutsUseCase(provideWorkoutRepository())
    }

    fun provideGetVideoUseCase(): GetVideoUseCase {
        return GetVideoUseCase(provideWorkoutRepository())
    }

    fun provideFilterWorkoutsUseCase(): FilterWorkoutsUseCase {
        return FilterWorkoutsUseCase()
    }
}