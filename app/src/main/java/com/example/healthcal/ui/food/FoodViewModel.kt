package com.example.healthcal.ui.food

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthcal.data.model.FoodLog
import com.example.healthcal.data.repository.FoodRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class FoodUiState(
    val loading: Boolean = true,
    val foods: List<FoodLog> = emptyList(),
    val error: String? = null,
    val saving: Boolean = false,
    val saved: Boolean = false,
    val editingFood: FoodLog? = null,
    val deletingId: Long? = null
) {
    val calories: Int get() = foods.sumOf { it.kalori }.toInt()
}

class FoodViewModel(
    private val repository: FoodRepository = FoodRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FoodUiState())
    val uiState: StateFlow<FoodUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            runCatching {
                withContext(Dispatchers.IO) { repository.getToday() }
            }.onSuccess { list ->
                _uiState.update { it.copy(loading = false, foods = list) }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(loading = false, error = e.message ?: "Terjadi kesalahan")
                }
            }
        }
    }

    fun addFood(
        name: String,
        meal: String,
        calories: Double,
        portion: String,
        carbs: Double?,
        protein: Double?,
        fat: Double?
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, error = null, saved = false) }
            runCatching {
                withContext(Dispatchers.IO) {
                    repository.add(name, meal, calories, portion, carbs, protein, fat)
                }
            }.onSuccess {
                _uiState.update { it.copy(saving = false, saved = true) }
                refresh()
            }.onFailure { e ->
                _uiState.update {
                    it.copy(saving = false, error = e.message ?: "Gagal menyimpan")
                }
            }
        }
    }

    fun startEdit(food: FoodLog) {
        _uiState.update { it.copy(editingFood = food, error = null, saved = false) }
    }

    fun cancelEdit() {
        _uiState.update { it.copy(editingFood = null, error = null) }
    }

    fun updateFood(
        id: Long,
        name: String,
        meal: String,
        calories: Double,
        portion: String,
        carbs: Double?,
        protein: Double?,
        fat: Double?
    ) {
        val originalConsumedAt = _uiState.value.editingFood?.consumedAt
            ?: java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", java.util.Locale.US).format(java.util.Date())

        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, error = null, saved = false) }
            runCatching {
                withContext(Dispatchers.IO) {
                    repository.update(id, name, meal, calories, portion, carbs, protein, fat, originalConsumedAt)
                }
            }.onSuccess {
                _uiState.update {
                    it.copy(saving = false, saved = true, editingFood = null)
                }
                refresh()
            }.onFailure { e ->
                _uiState.update {
                    it.copy(saving = false, error = e.message ?: "Gagal memperbarui makanan")
                }
            }
        }
    }

    fun deleteFood(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(deletingId = id, error = null) }
            runCatching {
                withContext(Dispatchers.IO) {
                    repository.delete(id)
                }
            }.onSuccess {
                _uiState.update { current ->
                    current.copy(
                        deletingId = null,
                        foods = current.foods.filterNot { it.id == id }
                    )
                }
                refresh()
            }.onFailure { e ->
                _uiState.update {
                    it.copy(deletingId = null, error = e.message ?: "Gagal menghapus makanan")
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(error = null, saved = false) }
    }
}