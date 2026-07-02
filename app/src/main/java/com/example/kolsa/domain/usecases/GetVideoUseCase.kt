package com.example.kolsa.domain.usecases

import com.example.kolsa.domain.models.Video
import com.example.kolsa.domain.repository.WorkoutRepository

class GetVideoUseCase (
    private val repository: WorkoutRepository
) {
    suspend operator fun invoke(workoutId: Int): Result<Video> =
        repository.getVideo(workoutId)
}