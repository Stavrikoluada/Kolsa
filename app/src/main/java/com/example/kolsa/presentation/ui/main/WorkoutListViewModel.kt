package com.example.kolsa.presentation.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kolsa.domain.models.Workout
import com.example.kolsa.domain.models.WorkoutType
import com.example.kolsa.domain.usecases.FilterWorkoutsUseCase
import com.example.kolsa.domain.usecases.GetWorkoutsUseCase
import com.example.kolsa.presentation.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WorkoutListViewModel (
    private val getWorkoutsUseCase: GetWorkoutsUseCase,
    private val filterWorkoutsUseCase: FilterWorkoutsUseCase
) : ViewModel() {

    private val _workoutsState = MutableStateFlow<UiState<List<Workout>>>(UiState.Loading)
    val workoutsState: StateFlow<UiState<List<Workout>>> = _workoutsState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilterType = MutableStateFlow<WorkoutType?>(null)

    private var allWorkouts: List<Workout> = emptyList()

    init {
        loadWorkouts()
    }

    fun loadWorkouts() {
        viewModelScope.launch {
            _workoutsState.value = UiState.Loading
            val result = getWorkoutsUseCase()
            result.onSuccess { workouts ->
                allWorkouts = workouts
                applyFilters()
            }.onFailure { error ->
                _workoutsState.value = UiState.Error(error.message ?: "Ошибка загрузки")
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        applyFilters()
    }

    fun setFilterType(type: WorkoutType?) {
        _selectedFilterType.value = type
        applyFilters()
    }

    private fun applyFilters() {
        val filtered = filterWorkoutsUseCase(
            workouts = allWorkouts,
            searchQuery = _searchQuery.value,
            filterType = _selectedFilterType.value
        )

        _workoutsState.value = if (filtered.isEmpty()) {
            UiState.Empty
        } else {
            UiState.Success(filtered)
        }
    }
}