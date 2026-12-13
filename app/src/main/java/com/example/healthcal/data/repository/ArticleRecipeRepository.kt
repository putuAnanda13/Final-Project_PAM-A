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
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID

class ArticleRecipeRepository {
    private val http = OkHttpClient()
    private val json = Json { 
        ignoreUnknownKeys = true 
        explicitNulls = false
    }

    suspend fun getProfileName(userId: String? = null): String? = withContext(Dispatchers.IO) {
        val token = TokenManager.getAccessToken() ?: BuildConfig.SUPABASE_ANON_KEY
        val urlBuilder = "${BuildConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/profile".toHttpUrl().newBuilder()
            .addQueryParameter("select", "nama,email")

        if (!userId.isNullOrBlank()) {
            urlBuilder.addQueryParameter("id", "eq.$userId")
        }

        try {
            val request = Request.Builder()
                .url(urlBuilder.build())
                .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
                .header("Authorization", "Bearer $token")
                .header("Accept", "application/json")
                .get()
                .build()

            http.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val body = response.body?.string().orEmpty()
                val jsonArray = json.parseToJsonElement(body).jsonArray
                if (jsonArray.isNotEmpty()) {
                    val obj = jsonArray[0].jsonObject
                    val nama = obj["nama"]?.jsonPrimitive?.contentOrNull
                    val email = obj["email"]?.jsonPrimitive?.contentOrNull
                    nama?.takeIf { it.isNotBlank() } ?: email?.substringBefore('@')?.replaceFirstChar { it.uppercase() }
                } else null
            }
        } catch (_: Exception) {
            null
        }
    }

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

        // Percobaan 1: Mengirim payload lengkap (termasuk author_name jika ada)
        val firstAttemptBody = json.encodeToString(newArticle).toRequestBody("application/json".toMediaType())
        val firstRequest = Request.Builder()
            .url(url)
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .header("Authorization", "Bearer $token")
            .header("Content-Type", "application/json")
            .header("Prefer", "return=representation")
            .post(firstAttemptBody)
            .build()

        http.newCall(firstRequest).execute().use { response ->
            val responseBody = response.body?.string().orEmpty()
            if (response.isSuccessful) {
                val list = json.decodeFromString<List<Article>>(responseBody)
                return@withContext list.firstOrNull() ?: error("Data artikel baru tidak dapat dikembalikan.")
            }

            // Fallback jika tabel Supabase belum memiliki kolom author_name (PGRST204)
            if (responseBody.contains("PGRST204") && responseBody.contains("author_name")) {
                val fallbackJson = buildString {
                    append("{")
                    append("\"judul\":").append(json.encodeToString(newArticle.judul))
                    append(",\"kategori\":").append(json.encodeToString(newArticle.kategori))
                    append(",\"konten\":").append(json.encodeToString(newArticle.konten))
                    if (!newArticle.ringkasan.isNullOrBlank()) {
                        append(",\"ringkasan\":").append(json.encodeToString(newArticle.ringkasan))
                    }
                    if (!newArticle.imageUrl.isNullOrBlank()) {
                        append(",\"gambar_url\":").append(json.encodeToString(newArticle.imageUrl))
                    }
                    append("}")
                }

                val fallbackRequest = Request.Builder()
                    .url(url)
                    .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    .header("Authorization", "Bearer $token")
                    .header("Content-Type", "application/json")
                    .header("Prefer", "return=representation")
                    .post(fallbackJson.toRequestBody("application/json".toMediaType()))
                    .build()

                http.newCall(fallbackRequest).execute().use { fbResponse ->
                    val fbBody = fbResponse.body?.string().orEmpty()
                    check(fbResponse.isSuccessful) { "Gagal mempublikasikan artikel (${fbResponse.code}): $fbBody" }
                    val list = json.decodeFromString<List<Article>>(fbBody)
                    return@withContext list.firstOrNull() ?: error("Data artikel baru tidak dapat dikembalikan.")
                }
            }

            error("Gagal mempublikasikan artikel (${response.code}): $responseBody")
        }
    }

    suspend fun updateArticle(
        id: Long,
        title: String,
        category: String,
        summary: String?,
        content: String,
        imageUrl: String?
    ): Article = withContext(Dispatchers.IO) {
        val token = TokenManager.getAccessToken() ?: error("Sesi berakhir. Silakan login kembali.")
        val url = "${BuildConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/artikel_kesehatan".toHttpUrl().newBuilder()
            .addQueryParameter("id", "eq.$id")
            .build()

        val payload = buildJsonObject {
            put("judul", title.trim())
            put("kategori", category)
            if (summary.isNullOrBlank()) put("ringkasan", JsonNull) else put("ringkasan", summary.trim())
            put("konten", content.trim())
            if (imageUrl.isNullOrBlank()) put("gambar_url", JsonNull) else put("gambar_url", imageUrl)
        }

        val request = Request.Builder()
            .url(url)
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .header("Authorization", "Bearer $token")
            .header("Content-Type", "application/json")
            .header("Prefer", "return=representation")
            .patch(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()

        http.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            check(response.isSuccessful) { "Gagal memperbarui artikel (${response.code}): $body" }
            val list = json.decodeFromString<List<Article>>(body)
            list.firstOrNull() ?: error("Artikel tidak ditemukan atau Anda tidak memiliki izin.")
        }
    }

    suspend fun deleteArticle(id: Long) = withContext(Dispatchers.IO) {
        val token = TokenManager.getAccessToken() ?: error("Sesi berakhir. Silakan login kembali.")
        val url = "${BuildConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/artikel_kesehatan".toHttpUrl().newBuilder()
            .addQueryParameter("id", "eq.$id")
            .build()

        val request = Request.Builder()
            .url(url)
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .header("Authorization", "Bearer $token")
            .header("Accept", "application/json")
            .delete()
            .build()

        http.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            check(response.isSuccessful) { "Gagal menghapus artikel (${response.code}): $body" }
        }
    }
}
