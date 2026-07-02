package com.example.kolsa.domain.repository

import com.example.kolsa.domain.models.Video
import com.example.kolsa.domain.models.Workout

interface WorkoutRepository {
    suspend fun getWorkouts(): Result<List<Workout>>
    suspend fun getVideo(workoutId: Int): Result<Video>
}