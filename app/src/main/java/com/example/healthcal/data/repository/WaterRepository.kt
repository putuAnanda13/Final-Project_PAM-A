package com.example.healthcal.data.repository

import com.example.healthcal.BuildConfig
import com.example.healthcal.data.local.TokenManager
import com.example.healthcal.data.model.DrinkLog
import com.example.healthcal.data.model.NewDrinkLog
import com.example.healthcal.data.model.UpdateDrinkLog
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class WaterRepository {
    private val http = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    fun getToday(): List<DrinkLog> {
        val token = requireToken()
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val start = formatTimestamp(calendar.time)
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        val end = formatTimestamp(calendar.time)

        val url = "${BuildConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/minuman".toHttpUrl().newBuilder()
            .addQueryParameter("select", "*")
            .addQueryParameter("and", "(waktu_konsumsi.gte.$start,waktu_konsumsi.lt.$end)")
            .addQueryParameter("order", "created_at.desc")
            .build()

        http.newCall(request(url.toString(), token).get().build()).execute().use { response ->
            val body = response.body?.string().orEmpty()
            check(response.isSuccessful) { "Gagal memuat minuman (${response.code}): $body" }
            return json.decodeFromString(body)
        }
    }

    fun add(drinkName: String, category: String, volumeMl: Double, calories: Double = 0.0) {
        val token = requireToken()
        val item = NewDrinkLog(
            namaMinuman = drinkName,
            kategori = category,
            volume = volumeMl,
            kalori = calories,
            waktuKonsumsi = formatTimestamp(Date())
        )
        val body = json.encodeToString(item).toRequestBody("application/json".toMediaType())
        val url = "${BuildConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/minuman"

        http.newCall(request(url, token).post(body).addHeader("Prefer", "return=minimal").build()).execute().use { response ->
            val message = response.body?.string().orEmpty()
            check(response.isSuccessful) { "Gagal menyimpan minuman (${response.code}): $message" }
        }
    }

    fun update(id: Long, drinkName: String, category: String, volumeMl: Double, calories: Double = 0.0) {
        val token = requireToken()
        val item = UpdateDrinkLog(
            namaMinuman = drinkName,
            kategori = category,
            volume = volumeMl,
            kalori = calories
        )
        val body = json.encodeToString(item).toRequestBody("application/json".toMediaType())
        val url = "${BuildConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/minuman".toHttpUrl().newBuilder()
            .addQueryParameter("id", "eq.$id")
            .build()

        http.newCall(request(url.toString(), token).patch(body).addHeader("Prefer", "return=minimal").build()).execute().use { response ->
            val message = response.body?.string().orEmpty()
            check(response.isSuccessful) { "Gagal memperbarui minuman (${response.code}): $message" }
        }
    }

    fun delete(id: Long) {
        val token = requireToken()
        val url = "${BuildConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/minuman".toHttpUrl().newBuilder()
            .addQueryParameter("id", "eq.$id")
            .build()

        http.newCall(request(url.toString(), token).delete().build()).execute().use { response ->
            val message = response.body?.string().orEmpty()
            check(response.isSuccessful) { "Gagal menghapus minuman (${response.code}): $message" }
        }
    }

    private fun requireToken() = TokenManager.getAccessToken() ?: error("Sesi berakhir. Silakan masuk kembali.")

    private fun formatTimestamp(date: Date): String =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).format(date)

    private fun request(url: String, token: String) = Request.Builder().url(url)
        .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
        .header("Authorization", "Bearer $token")
        .header("Accept", "application/json")
}