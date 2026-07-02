package com.example.kolsa.presentation.ui.main

import androidx.recyclerview.widget.RecyclerView
import com.example.kolsa.databinding.ItemWorkoutBinding
import com.example.kolsa.domain.models.Workout

class WorkoutViewHolder(
    private val binding: ItemWorkoutBinding,
    private val onItemClick: (Workout) -> Unit
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(workout: Workout) {
        binding.apply {
            titleText.text = workout.title
            typeText.text = workout.type.displayName
            durationText.text = workout.duration
            descriptionText.text = workout.description ?: "Нет описания"

            root.setOnClickListener {
                onItemClick(workout)
            }
        }
    }
}