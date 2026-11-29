package com.example.healthcal.data.repository

import com.example.healthcal.BuildConfig
import com.example.healthcal.data.local.TokenManager
import com.example.healthcal.data.model.Article
import com.example.healthcal.data.model.NewArticle
import com.example.healthcal.data.supabase
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID

class ArticleRecipeRepository {
    private val http = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun getArticles(category: String? = null, query: String? = null): List<Article> = withContext(Dispatchers.IO) {
        val token = TokenManager.getAccessToken() ?: BuildConfig.SUPABASE_ANON_KEY
        val urlBuilder = "${BuildConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/artikel_kesehatan".toHttpUrl().newBuilder()
            .addQueryParameter("select", "*")
            .addQueryParameter("order", "created_at.desc")

        if (!category.isNullOrBlank() && !category.equals("All", ignoreCase = true) && !category.equals("Semua", ignoreCase = true)) {
            urlBuilder.addQueryParameter("kategori", "eq.$category")
        }

        if (!query.isNullOrBlank()) {
            urlBuilder.addQueryParameter("judul", "ilike.*$query*")
        }

        val request = Request.Builder()
            .url(urlBuilder.build())
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .header("Authorization", "Bearer $token")
            .header("Accept", "application/json")
            .get()
            .build()

        http.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            check(response.isSuccessful) { "Gagal memuat artikel (${response.code}): $body" }
            json.decodeFromString<List<Article>>(body)
        }
    }

    suspend fun getArticleById(id: Long): Article? = withContext(Dispatchers.IO) {
        val token = TokenManager.getAccessToken() ?: BuildConfig.SUPABASE_ANON_KEY
        val url = "${BuildConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/artikel_kesehatan".toHttpUrl().newBuilder()
            .addQueryParameter("select", "*")
            .addQueryParameter("id", "eq.$id")
            .build()

        val request = Request.Builder()
            .url(url)
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .header("Authorization", "Bearer $token")
            .header("Accept", "application/json")
            .get()
            .build()

        http.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) return@withContext null
            val list = json.decodeFromString<List<Article>>(body)
            list.firstOrNull()
        }
    }

    suspend fun uploadArticleImage(bytes: ByteArray, fileName: String, mimeType: String = "image/jpeg"): String = withContext(Dispatchers.IO) {
        val cleanName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val uniquePath = "${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}_$cleanName"

        try {
            // First attempt using supabase-kt storage plugin
            val bucket = supabase.storage.from("article-images")
            bucket.upload(uniquePath, bytes) {
                upsert = true
            }
            return@withContext bucket.publicUrl(uniquePath)
        } catch (e: Exception) {
            // Fallback to direct Supabase Storage REST API
            val token = TokenManager.getAccessToken() ?: BuildConfig.SUPABASE_ANON_KEY
            val url = "${BuildConfig.SUPABASE_URL.trimEnd('/')}/storage/v1/object/article-images/$uniquePath"
            val requestBody = bytes.toRequestBody(mimeType.toMediaType())
            val request = Request.Builder()
                .url(url)
                .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
                .header("Authorization", "Bearer $token")
                .header("x-upsert", "true")
                .post(requestBody)
                .build()

            http.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                check(response.isSuccessful) { "Gagal upload gambar (${response.code}): $body" }
            }

            return@withContext "${BuildConfig.SUPABASE_URL.trimEnd('/')}/storage/v1/object/public/article-images/$uniquePath"
        }
    }

    suspend fun createArticle(newArticle: NewArticle): Article = withContext(Dispatchers.IO) {
        val token = TokenManager.getAccessToken() ?: error("Sesi berakhir. Silakan login kembali.")
        val url = "${BuildConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/artikel_kesehatan"
        val body = json.encodeToString(newArticle).toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(url)
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .header("Authorization", "Bearer $token")
            .header("Content-Type", "application/json")
            .header("Prefer", "return=representation")
            .post(body)
            .build()

        http.newCall(request).execute().use { response ->
            val responseBody = response.body?.string().orEmpty()
            check(response.isSuccessful) { "Gagal mempublikasikan artikel (${response.code}): $responseBody" }
            val list = json.decodeFromString<List<Article>>(responseBody)
            list.firstOrNull() ?: error("Data artikel baru tidak dapat dikembalikan.")
        }
    }
}
