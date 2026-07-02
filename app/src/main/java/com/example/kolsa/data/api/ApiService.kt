package com.example.kolsa.data.api

import com.example.kolsa.data.models.VideoDto
import com.example.kolsa.data.models.WorkoutDto
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("get_workouts")
    suspend fun getWorkouts(): List<WorkoutDto>

    @GET("get_video")
    suspend fun getVideo(@Query("id") workoutId: Int): VideoDto
}