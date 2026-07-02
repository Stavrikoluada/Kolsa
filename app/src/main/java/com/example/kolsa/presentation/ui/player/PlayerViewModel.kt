package com.example.kolsa.presentation.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kolsa.domain.models.Video
import com.example.kolsa.domain.usecases.GetVideoUseCase
import com.example.kolsa.presentation.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PlayerViewModel (
    private val getVideoUseCase: GetVideoUseCase,
    private val workoutId: Int
) : ViewModel() {

    private val _videoState = MutableStateFlow<UiState<Video>>(UiState.Loading)
    val videoState: StateFlow<UiState<Video>> = _videoState.asStateFlow()

    init {
        if (workoutId != -1) {
            loadVideo()
        }
    }

    fun loadVideo() {
        viewModelScope.launch {
            _videoState.value = UiState.Loading
            val result = getVideoUseCase(workoutId)
            result.onSuccess { video ->
                _videoState.value = UiState.Success(video)
            }.onFailure { error ->
                _videoState.value = UiState.Error(error.message ?: "Ошибка загрузки видео")
            }
        }
    }
}