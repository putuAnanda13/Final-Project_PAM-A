package com.example.healthcal.data.repository

import com.example.healthcal.BuildConfig
import com.example.healthcal.data.local.TokenManager
import com.example.healthcal.data.model.NewWorkoutLog
import com.example.healthcal.data.model.UpdateWorkoutLog
import com.example.healthcal.data.model.WorkoutLog
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WorkoutRepository {
    private val http = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    fun getToday(): List<WorkoutLog> {
        val token = requireToken()
        val today = formatDate(Date())

        val url = "${BuildConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/workout".toHttpUrl().newBuilder()
            .addQueryParameter("select", "*")
            .addQueryParameter("tanggal_aktivitas", "eq.$today")
            .addQueryParameter("order", "created_at.desc")
            .build()

        http.newCall(request(url.toString(), token).get().build()).execute().use { response ->
            val body = response.body?.string().orEmpty()
            check(response.isSuccessful) { "Gagal memuat aktivitas olahraga (${response.code}): $body" }
            return json.decodeFromString(body)
        }
    }
    fun add(activityName: String, intensity: String, durationMinutes: Int, caloriesBurned: Double, notes: String? = null
    ) {
        val token = requireToken()
        val item = NewWorkoutLog(
            activityName = activityName,
            intensitas = intensity,
            durationMinutes = durationMinutes,
            caloriesBurned = caloriesBurned,
            catatan = notes?.takeIf { it.isNotBlank() },
            activityDate = formatDate(Date())
        )
        val body = json.encodeToString(item).toRequestBody("application/json".toMediaType())
        val url = "${BuildConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/workout"

        http.newCall(request(url, token).post(body).addHeader("Prefer", "return=minimal").build()).execute().use { response ->
            val message = response.body?.string().orEmpty()
            check(response.isSuccessful) { "Gagal menyimpan aktivitas olahraga (${response.code}): $message" }
        }
    }

    fun update(id: Long, activityName: String, intensity: String, durationMinutes: Int, caloriesBurned: Double, notes: String? = null
    ) {
        val token = requireToken()
        val item = UpdateWorkoutLog(
            activityName = activityName,
            intensitas = intensity,
            durationMinutes = durationMinutes,
            caloriesBurned = caloriesBurned,
            catatan = notes?.takeIf { it.isNotBlank() }
        )
        val body = json.encodeToString(item).toRequestBody("application/json".toMediaType())
        val url = "${BuildConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/workout".toHttpUrl().newBuilder()
            .addQueryParameter("id", "eq.$id")
            .build()

        http.newCall(request(url.toString(), token).patch(body).addHeader("Prefer", "return=minimal").build()).execute().use { response ->
            val message = response.body?.string().orEmpty()
            check(response.isSuccessful) { "Gagal memperbarui aktivitas olahraga (${response.code}): $message" }
        }
    }

    fun delete(id: Long) {
        val token = requireToken()
        val url = "${BuildConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/workout".toHttpUrl().newBuilder()
            .addQueryParameter("id", "eq.$id")
            .build()

        http.newCall(request(url.toString(), token).delete().build()).execute().use { response ->
            val message = response.body?.string().orEmpty()
            check(response.isSuccessful) { "Gagal menghapus aktivitas olahraga (${response.code}): $message" }
        }
    }

    private fun requireToken() = TokenManager.getAccessToken() ?: error("Sesi berakhir. Silakan masuk kembali.")

    private fun formatDate(date: Date): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)

    private fun request(url: String, token: String) = Request.Builder().url(url)
        .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
        .header("Authorization", "Bearer $token")
        .header("Accept", "application/json")
}

