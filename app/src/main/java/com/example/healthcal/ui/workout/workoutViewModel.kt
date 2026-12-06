package com.example.healthcal.ui.workout

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthcal.data.model.WorkoutLog
import com.example.healthcal.data.repository.WorkoutRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class WorkoutUiState(
    val workouts: List<WorkoutLog> = emptyList(),
    val totalDurationMinutes: Int = 0,
    val totalCaloriesBurned: Int = 0,
    val targetCaloriesBurned: Int = 0,
    val targetDurationMinutes: Int = 0,
    val loading: Boolean = false,
    val saving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null
)

class WorkoutViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = WorkoutRepository()
    private val prefs = application.getSharedPreferences("workout_target_prefs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(
        WorkoutUiState(
            targetCaloriesBurned = prefs.getInt("target_calories", 0),
            targetDurationMinutes = prefs.getInt("target_duration", 0)
        )
    )
    val uiState: StateFlow<WorkoutUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }
    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            runCatching {
                withContext(Dispatchers.IO) { repository.getToday() }
            }.onSuccess { list ->
                _uiState.update {
                    it.copy(
                        workouts = list,
                        totalDurationMinutes = list.sumOf { w -> w.durationMinutes },
                        totalCaloriesBurned = list.sumOf { w -> w.caloriesBurned }.toInt(),
                        loading = false
                    )
                }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(loading = false, error = e.message ?: "Gagal memuat aktivitas olahraga")
                }
            }
        }
    }

    fun addWorkout(activityName: String, intensity: String, durationMinutes: Int, caloriesBurned: Double, notes: String? = null
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, error = null, saved = false) }
            runCatching {
                withContext(Dispatchers.IO) {
                    repository.add(activityName, intensity, durationMinutes, caloriesBurned, notes)
                }
            }.onSuccess {
                _uiState.update { it.copy(saving = false, saved = true) }
                refresh()
            }.onFailure { e ->
                _uiState.update {
                    it.copy(saving = false, error = e.message ?: "Gagal menyimpan aktivitas olahraga")
                }
            }
        }
    }

    fun updateWorkout(id: Long, activityName: String, intensity: String, durationMinutes: Int, caloriesBurned: Double, notes: String? = null
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, error = null, saved = false) }
            runCatching {
                withContext(Dispatchers.IO) {
                    repository.update(id, activityName, intensity, durationMinutes, caloriesBurned, notes)
                }
            }.onSuccess {
                _uiState.update { it.copy(saving = false, saved = true) }
                refresh()
            }.onFailure { e ->
                _uiState.update {
                    it.copy(saving = false, error = e.message ?: "Gagal memperbarui aktivitas olahraga")
                }
            }
        }
    }

    fun deleteWorkout(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(error = null) }
            runCatching {
                withContext(Dispatchers.IO) { repository.delete(id) }
            }.onSuccess {
                refresh()
            }.onFailure { e ->
                _uiState.update {
                    it.copy(error = e.message ?: "Gagal menghapus aktivitas olahraga")
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(saved = false, error = null) }
    }

    fun updateTargets(calorieTarget: Int, durationTarget: Int) {
        val validCalories = calorieTarget.coerceAtLeast(0)
        val validDuration = durationTarget.coerceAtLeast(0)

        prefs.edit()
            .putInt("target_calories", validCalories)
            .putInt("target_duration", validDuration)
            .apply()

        _uiState.update {
            it.copy(
                targetCaloriesBurned = validCalories,
                targetDurationMinutes = validDuration
            )
        }
    }
}