package com.example.kolsa.domain.usecases

import com.example.kolsa.domain.models.Workout
import com.example.kolsa.domain.models.WorkoutType


class FilterWorkoutsUseCase() {

    operator fun invoke(
        workouts: List<Workout>,
        searchQuery: String?,
        filterType: WorkoutType?
    ): List<Workout> {
        var result = workouts

        // Фильтрация по типу
        filterType?.let { type ->
            result = result.filter { it.type == type }
        }

        // Поиск по названию (регистронезависимый)
        searchQuery?.takeIf { it.isNotBlank() }?.let { query ->
            result = result.filter {
                it.title.contains(query, ignoreCase = true)
            }
        }

        return result
    }
}