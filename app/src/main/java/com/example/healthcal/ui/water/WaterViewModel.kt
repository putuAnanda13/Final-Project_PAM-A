package com.example.healthcal.ui.water

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthcal.data.model.DrinkLog
import com.example.healthcal.data.repository.WaterRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class WaterTrackerUiState(
    val drinks: List<DrinkLog> = emptyList(),
    val totalVolumeMl: Int = 0,
    val totalCalories: Int = 0,
    val targetMl: Int = 2000,
    val loading: Boolean = false,
    val saving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null
)

class WaterTrackerViewModel(
    private val repository: WaterRepository = WaterRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(WaterTrackerUiState())
    val uiState: StateFlow<WaterTrackerUiState> = _uiState.asStateFlow()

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
                        drinks = list,
                        totalVolumeMl = list.sumOf { d -> d.volume }.toInt(),
                        totalCalories = list.sumOf { d -> d.kalori }.toInt(),
                        loading = false
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(loading = false, error = e.message ?: "Gagal memuat data minuman") }
            }
        }
    }

    fun addDrink(name: String, category: String, volumeMl: Double, calories: Double = 0.0) {
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, error = null, saved = false) }
            runCatching {
                withContext(Dispatchers.IO) {
                    repository.add(name, category, volumeMl, calories)
                }
            }.onSuccess {
                _uiState.update { it.copy(saving = false, saved = true) }
                refresh()
            }.onFailure { e ->
                _uiState.update { it.copy(saving = false, error = e.message ?: "Gagal menyimpan minuman") }
            }
        }
    }

    fun updateDrink(id: Long, name: String, category: String, volumeMl: Double, calories: Double = 0.0) {
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, error = null, saved = false) }
            runCatching {
                withContext(Dispatchers.IO) {
                    repository.update(id, name, category, volumeMl, calories)
                }
            }.onSuccess {
                _uiState.update { it.copy(saving = false, saved = true) }
                refresh()
            }.onFailure { e ->
                _uiState.update { it.copy(saving = false, error = e.message ?: "Gagal memperbarui minuman") }
            }
        }
    }

    fun deleteDrink(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(error = null) }
            runCatching {
                withContext(Dispatchers.IO) { repository.delete(id) }
            }.onSuccess {
                refresh()
            }.onFailure { e ->
                _uiState.update { it.copy(error = e.message ?: "Gagal menghapus minuman") }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(saved = false, error = null) }
    }
}