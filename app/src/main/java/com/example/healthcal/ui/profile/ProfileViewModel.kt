package com.example.healthcal.ui.profile

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthcal.data.model.UserProfile
import com.example.healthcal.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isUploadingAvatar: Boolean = false,
    val saveSuccess: Boolean = false,
    val error: String? = null,
    val profile: UserProfile = UserProfile(),
)

class ProfileViewModel(
    private val repository: ProfileRepository = ProfileRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val userProfile = repository.getProfile()
                if (userProfile != null) {
                    _uiState.update { it.copy(isLoading = false, profile = userProfile) }
                } else {
                    _uiState.update { it.copy(isLoading = false) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Gagal memuat profil"
                    )
                }
            }
        }
    }

    fun saveProfile(
        context: Context,
        nama: String,
        jenisKelamin: String,
        tanggalLahir: String,
        tinggiBadan: Double?,
        beratBadan: Double?,
        targetKalori: Int,
        aktivitasHarian: String,
        avatarUri: Uri?
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    saveSuccess = false,
                    error = null
                )
            }

            try {
                var avatarUrl = _uiState.value.profile.avatarUrl

                if (avatarUri != null) {
                    _uiState.update { it.copy(isUploadingAvatar = true) }
                    val contentResolver = context.contentResolver
                    val inputStream = contentResolver.openInputStream(avatarUri)
                    val bytes = inputStream?.use { it.readBytes() }
                    if (bytes != null && bytes.isNotEmpty()) {
                        val fileName = avatarUri.lastPathSegment ?: "avatar.jpg"
                        val mimeType = contentResolver.getType(avatarUri) ?: "image/jpeg"
                        avatarUrl = repository.uploadAvatar(bytes, fileName, mimeType)
                    }
                    _uiState.update { it.copy(isUploadingAvatar = false) }
                }

                val currentProfile = _uiState.value.profile
                val updatedProfile = currentProfile.copy(
                    nama = nama.trim(),
                    jenisKelamin = jenisKelamin,
                    tanggalLahir = tanggalLahir,
                    tinggiBadan = tinggiBadan,
                    beratBadan = beratBadan,
                    targetKalori = targetKalori,
                    aktivitasHarian = aktivitasHarian,
                    avatarUrl = avatarUrl
                )

                val result = repository.updateProfile(updatedProfile)

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        isUploadingAvatar = false,
                        saveSuccess = true,
                        profile = result
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        isUploadingAvatar = false,
                        saveSuccess = false,
                        error = e.message ?: "Gagal menyimpan profil"
                    )
                }
            }
        }
    }

    fun resetSaveSuccess() {
        _uiState.update { it.copy(saveSuccess = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
