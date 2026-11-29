package com.example.healthcal.data.repository

import com.example.healthcal.BuildConfig
import com.example.healthcal.data.local.TokenManager
import com.example.healthcal.data.model.UserProfile
import com.example.healthcal.data.supabase
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID

class ProfileRepository {
    private val http = OkHttpClient()
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    suspend fun getProfile(): UserProfile? = withContext(Dispatchers.IO) {
        val token = TokenManager.getAccessToken() ?: return@withContext null
        val url = "${BuildConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/profile".toHttpUrl().newBuilder()
            .addQueryParameter("select", "*")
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
            val list = json.decodeFromString<List<UserProfile>>(body)
            list.firstOrNull()
        }
    }

    suspend fun updateProfile(profile: UserProfile): UserProfile = withContext(Dispatchers.IO) {
        val token = TokenManager.getAccessToken() ?: error("Sesi berakhir. Silakan masuk kembali.")
        val url = "${BuildConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/profile"

        // Build payload as JsonObject so kotlinx.serialization knows every type
        val payload = buildJsonObject {
            profile.nama?.let { put("nama", it) }
            profile.jenisKelamin?.let { put("jenis_kelamin", it) }
            profile.tanggalLahir?.let { put("tanggal_lahir", it) }
            profile.tinggiBadan?.let { put("tinggi_badan", it) }
            profile.beratBadan?.let { put("berat_badan", it) }
            profile.targetKalori?.let { put("target_kalori", it) }
            profile.aktivitasHarian?.let { put("aktivitas_harian", it) }
            profile.avatarUrl?.let { put("avatar_url", it) }
        }

        val jsonBody = payload.toString().toRequestBody("application/json".toMediaType())

        // Try PATCH
        val request = Request.Builder()
            .url(url)
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .header("Authorization", "Bearer $token")
            .header("Content-Type", "application/json")
            .header("Prefer", "return=representation")
            .patch(jsonBody)
            .build()

        http.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (response.isSuccessful) {
                val list = json.decodeFromString<List<UserProfile>>(body)
                val updated = list.firstOrNull()
                if (updated != null) return@withContext updated
            }

            // Fallback: If PATCH returned empty or failed because row doesn't exist, try POST / upsert
            val upsertRequest = Request.Builder()
                .url(url)
                .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
                .header("Authorization", "Bearer $token")
                .header("Content-Type", "application/json")
                .header("Prefer", "resolution=merge-duplicates,return=representation")
                .post(jsonBody)
                .build()

            http.newCall(upsertRequest).execute().use { upsertResponse ->
                val upsertBody = upsertResponse.body?.string().orEmpty()
                check(upsertResponse.isSuccessful) { "Gagal memperbarui profil (${upsertResponse.code}): $upsertBody" }
                val list = json.decodeFromString<List<UserProfile>>(upsertBody)
                list.firstOrNull() ?: profile
            }
        }
    }

    suspend fun uploadAvatar(bytes: ByteArray, fileName: String, mimeType: String = "image/jpeg"): String = withContext(Dispatchers.IO) {
        val cleanName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val uniquePath = "avatar_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}_$cleanName"

        try {
            val bucket = supabase.storage.from("avatars")
            bucket.upload(uniquePath, bytes) {
                upsert = true
            }
            return@withContext bucket.publicUrl(uniquePath)
        } catch (_: Exception) {
            // Fallback to article-images bucket or direct REST if avatars bucket is not yet created
            try {
                val bucket = supabase.storage.from("article-images")
                bucket.upload("avatars/$uniquePath", bytes) {
                    upsert = true
                }
                return@withContext bucket.publicUrl("avatars/$uniquePath")
            } catch (e: Exception) {
                val token = TokenManager.getAccessToken() ?: BuildConfig.SUPABASE_ANON_KEY
                val url = "${BuildConfig.SUPABASE_URL.trimEnd('/')}/storage/v1/object/article-images/avatars/$uniquePath"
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
                    check(response.isSuccessful) { "Gagal upload avatar (${response.code}): $body" }
                }

                return@withContext "${BuildConfig.SUPABASE_URL.trimEnd('/')}/storage/v1/object/public/article-images/avatars/$uniquePath"
            }
        }
    }
}
