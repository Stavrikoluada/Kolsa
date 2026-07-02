package com.example.kolsa.domain.models

data class Workout(
    val id: Int,
    val title: String,
    val description: String?,
    val type: WorkoutType,
    val duration: String
)

enum class WorkoutType(val value: Int, val displayName: String) {
    TRAINING(1, "Тренировка"),
    LIVE(2, "Эфир"),
    COMPLEX(3, "Комплекс");

    companion object {
        fun fromInt(value: Int): WorkoutType? =
            entries.find { it.ordinal + 1 == value }
    }
}