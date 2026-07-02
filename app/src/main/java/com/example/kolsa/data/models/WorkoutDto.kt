package com.example.kolsa.data.models

import com.example.kolsa.domain.models.Workout
import com.example.kolsa.domain.models.WorkoutType
import com.squareup.moshi.Json

data class WorkoutDto(
    @Json(name = "id") val id: Int,
    @Json(name = "title") val title: String,
    @Json(name = "description") val description: String?,
    @Json(name = "type") val type: Int,
    @Json(name = "duration") val duration: String
) {
    fun toDomain(): Workout {
        return Workout(
            id = id,
            title = title,
            description = description,
            type = WorkoutType.fromInt(type) ?: WorkoutType.TRAINING,
            duration = duration
        )
    }
}