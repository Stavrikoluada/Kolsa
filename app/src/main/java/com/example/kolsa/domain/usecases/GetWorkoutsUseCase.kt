package com.example.kolsa.domain.usecases

import com.example.kolsa.domain.models.Workout
import com.example.kolsa.domain.repository.WorkoutRepository

class GetWorkoutsUseCase (
    private val repository: WorkoutRepository
) {
    suspend operator fun invoke(): Result<List<Workout>> =
        repository.getWorkouts()
}