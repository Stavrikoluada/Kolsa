package com.example.kolsa.presentation.ui.main

import android.annotation.SuppressLint
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.example.kolsa.databinding.ItemWorkoutBinding
import com.example.kolsa.domain.models.Workout

class WorkoutViewHolder(
    private val binding: ItemWorkoutBinding,
    private val onItemClick: (Workout) -> Unit
) : RecyclerView.ViewHolder(binding.root) {

    @SuppressLint("SetTextI18n")
    fun bind(workout: Workout) {
        binding.apply {
            titleText.text = workout.title
            typeText.text = "Тип: ${workout.type.displayName}"
            if (workout.duration == "workout") {
                durationText.visibility = View.GONE
            } else {
                durationText.visibility = View.VISIBLE
                durationText.text = "Длительность: ${workout.duration} мин"
            }
            descriptionText.text = workout.description ?: "Нет описания"

            root.setOnClickListener {
                onItemClick(workout)
            }
        }
    }
}