package com.example.healthcal.ui.article

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
    val uploadProgressMessage: String? = null,
    val articles: List<Article> = emptyList(),
    val featuredArticle: Article? = null,
    val selectedCategory: String = "Nutrition",
    val searchQuery: String = "",
    val error: String? = null,
    val saveSuccess: Boolean = false,
    val selectedArticleDetail: Article? = null
)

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
                val allArticles = repository.getArticles(category = category, query = query)

                // Pick first as featured or if empty null
                val featured = allArticles.firstOrNull()
                val list = if (allArticles.size > 1) allArticles.drop(1) else emptyList()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        featuredArticle = featured,
                        articles = list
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
        if (_uiState.value.selectedCategory == category) {
            // toggle or keep
            return
        }
        _uiState.update { it.copy(selectedCategory = category) }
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
        content: String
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

    fun viewArticleDetail(article: Article) {
        _uiState.update { it.copy(selectedArticleDetail = article) }
    }

    fun clearArticleDetail() {
        _uiState.update { it.copy(selectedArticleDetail = null) }
    }

    fun resetSaveSuccess() {
        _uiState.update { it.copy(saveSuccess = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
