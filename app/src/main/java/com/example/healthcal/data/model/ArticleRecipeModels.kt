package com.example.healthcal.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Article(
    val id: Long,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("author_name") val authorName: String? = null,
    val judul: String,
    val kategori: String, // "Nutrition", "Exercise", "Hydration", "Health"
    val ringkasan: String? = null,
    val konten: String,
    @SerialName("gambar_url") val imageUrl: String? = null,
    @SerialName("likes_count") val likesCount: Int = 0,
    @SerialName("created_at") val createdAt: String? = null
) {
    val kategoriLabel: String
        get() = articleCategoryLabel(kategori)
}

fun articleCategoryLabel(category: String): String = when (category.trim().lowercase()) {
    "nutrition", "nutrisi" -> "Nutrisi"
    "exercise", "olahraga" -> "Olahraga"
    "hydration", "hidrasi" -> "Hidrasi"
    "health", "kesehatan" -> "Kesehatan"
    else -> category
}

@Serializable
data class NewArticle(
    @SerialName("author_name") val authorName: String? = null,
    val judul: String,
    val kategori: String,
    val ringkasan: String? = null,
    val konten: String,
    @SerialName("gambar_url") val imageUrl: String? = null
)
