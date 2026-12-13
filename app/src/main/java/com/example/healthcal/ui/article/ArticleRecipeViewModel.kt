package com.example.healthcal.ui.article

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthcal.data.local.TokenManager
import com.example.healthcal.data.model.Article
import com.example.healthcal.data.model.NewArticle
import com.example.healthcal.data.repository.ArticleRecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ArticleRecipeUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isDeleting: Boolean = false,
    val uploadProgressMessage: String? = null,
    val articles: List<Article> = emptyList(),
    val currentUserId: String? = TokenManager.getUserId(),
    val selectedCategory: String? = null,
    val searchQuery: String = "",
    val error: String? = null,
    val saveSuccess: Boolean = false,
    val deleteSuccess: Boolean = false,
    val selectedArticleDetail: Article? = null
) {
    val myArticles: List<Article>
        get() = if (currentUserId.isNullOrBlank()) emptyList() else articles.filter { it.userId == currentUserId }

    val otherArticles: List<Article>
        get() = if (currentUserId.isNullOrBlank()) articles else articles.filter { it.userId != currentUserId }
}

class ArticleRecipeViewModel(
    private val repository: ArticleRecipeRepository = ArticleRecipeRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ArticleRecipeUiState())
    val uiState: StateFlow<ArticleRecipeUiState> = _uiState.asStateFlow()

    val categories = listOf("Nutrition", "Exercise", "Hydration", "Health")

    init {
        loadArticles()
    }

    fun loadArticles() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val category = _uiState.value.selectedCategory
                val query = _uiState.value.searchQuery
                val userId = TokenManager.getUserId()
                val allArticles = repository.getArticles(category = category, query = query)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        articles = allArticles,
                        currentUserId = userId
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Gagal memuat artikel"
                    )
                }
            }
        }
    }

    fun selectCategory(category: String) {
        val newCategory = if (_uiState.value.selectedCategory.equals(category, ignoreCase = true) || category.equals("All", ignoreCase = true)) {
            null
        } else {
            category
        }
        _uiState.update { it.copy(selectedCategory = newCategory) }
        loadArticles()
    }

    fun clearCategoryFilter() {
        _uiState.update { it.copy(selectedCategory = null) }
        loadArticles()
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadArticles()
    }

    fun publishArticle(
        context: Context,
        imageUri: Uri?,
        title: String,
        category: String,
        summary: String,
        content: String,
        authorName: String? = null
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    uploadProgressMessage = "Menyiapkan publikasi artikel...",
                    error = null,
                    saveSuccess = false
                )
            }

            try {
                var uploadedImageUrl: String? = null

                if (imageUri != null) {
                    _uiState.update { it.copy(uploadProgressMessage = "Mengunggah gambar ke Cloud Storage...") }
                    val contentResolver = context.contentResolver
                    val inputStream = contentResolver.openInputStream(imageUri)
                    val bytes = inputStream?.readBytes() ?: error("Gagal membaca file gambar")
                    inputStream.close()

                    val mimeType = contentResolver.getType(imageUri) ?: "image/jpeg"
                    val fileName = "article_cover_${System.currentTimeMillis()}.jpg"

                    uploadedImageUrl = repository.uploadArticleImage(
                        bytes = bytes,
                        fileName = fileName,
                        mimeType = mimeType
                    )
                }

                _uiState.update { it.copy(uploadProgressMessage = "Menyimpan artikel ke database...") }
                val newArticle = NewArticle(
                    authorName = authorName,
                    judul = title.trim(),
                    kategori = category,
                    ringkasan = summary.trim().ifBlank { null },
                    konten = content.trim(),
                    imageUrl = uploadedImageUrl
                )

                repository.createArticle(newArticle)

                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        uploadProgressMessage = null,
                        saveSuccess = true
                    )
                }

                loadArticles()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        uploadProgressMessage = null,
                        error = e.message ?: "Terjadi kesalahan saat publikasi artikel"
                    )
                }
            }
        }
    }

    fun updateArticle(
        context: Context,
        articleId: Long,
        existingImageUrl: String?,
        newImageUri: Uri?,
        title: String,
        category: String,
        summary: String,
        content: String
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    uploadProgressMessage = "Menyiapkan pembaruan artikel...",
                    error = null,
                    saveSuccess = false
                )
            }

            try {
                var finalImageUrl = existingImageUrl

                if (newImageUri != null) {
                    _uiState.update { it.copy(uploadProgressMessage = "Mengunggah gambar baru ke Cloud Storage...") }
                    val contentResolver = context.contentResolver
                    val inputStream = contentResolver.openInputStream(newImageUri)
                    val bytes = inputStream?.readBytes() ?: error("Gagal membaca file gambar")
                    inputStream.close()

                    val mimeType = contentResolver.getType(newImageUri) ?: "image/jpeg"
                    val fileName = "article_cover_${System.currentTimeMillis()}.jpg"

                    finalImageUrl = repository.uploadArticleImage(
                        bytes = bytes,
                        fileName = fileName,
                        mimeType = mimeType
                    )
                }

                _uiState.update { it.copy(uploadProgressMessage = "Menyimpan perubahan artikel...") }
                val updated = repository.updateArticle(
                    id = articleId,
                    title = title,
                    category = category,
                    summary = summary,
                    content = content,
                    imageUrl = finalImageUrl
                )

                _uiState.update { state ->
                    state.copy(
                        isSubmitting = false,
                        uploadProgressMessage = null,
                        saveSuccess = true,
                        selectedArticleDetail = if (state.selectedArticleDetail?.id == articleId) updated else state.selectedArticleDetail
                    )
                }

                loadArticles()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        uploadProgressMessage = null,
                        error = e.message ?: "Terjadi kesalahan saat memperbarui artikel"
                    )
                }
            }
        }
    }

    fun deleteArticle(articleId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, error = null, deleteSuccess = false) }
            try {
                repository.deleteArticle(articleId)
                _uiState.update { state ->
                    state.copy(
                        isDeleting = false,
                        deleteSuccess = true,
                        selectedArticleDetail = if (state.selectedArticleDetail?.id == articleId) null else state.selectedArticleDetail
                    )
                }
                loadArticles()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isDeleting = false,
                        error = e.message ?: "Gagal menghapus artikel"
                    )
                }
            }
        }
    }

    fun viewArticleDetail(article: Article) {
        _uiState.update { it.copy(selectedArticleDetail = article) }
    }

    fun clearArticleDetail() {
        _uiState.update { it.copy(selectedArticleDetail = null) }
    }

    suspend fun getAuthorName(userId: String?): String? = repository.getProfileName(userId)

    fun resetSaveSuccess() {
        _uiState.update { it.copy(saveSuccess = false) }
    }

    fun resetDeleteSuccess() {
        _uiState.update { it.copy(deleteSuccess = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
