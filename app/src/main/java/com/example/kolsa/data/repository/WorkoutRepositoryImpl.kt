package com.example.kolsa.data.repository

import com.example.kolsa.data.api.ApiService
import com.example.kolsa.domain.models.Video
import com.example.kolsa.domain.models.Workout
import com.example.kolsa.domain.repository.WorkoutRepository
import java.io.IOException

class WorkoutRepositoryImpl (
    private val apiService: ApiService
) : WorkoutRepository {

    override suspend fun getWorkouts(): Result<List<Workout>> {
        return try {
            val workouts = apiService.getWorkouts()
            Result.success(workouts.map { it.toDomain() })
        } catch (e: IOException) {
            Result.failure(Exception("Ошибка сети: ${e.message}"))
        } catch (e: Exception) {
            Result.failure(Exception("Ошибка загрузки тренировок: ${e.message}"))
        }
    }

    override suspend fun getVideo(workoutId: Int): Result<Video> {
        return try {
            val video = apiService.getVideo(workoutId)
            Result.success(video.toDomain())
        } catch (e: IOException) {
            Result.failure(Exception("Ошибка сети при загрузке видео: ${e.message}"))
        } catch (e: Exception) {
            Result.failure(Exception("Ошибка загрузки видео: ${e.message}"))
        }
    }
}