package com.example.healthcal.data.local

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import com.example.healthcal.HealthCalApp
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Manages access & refresh token persistence using SharedPreferences.
 *
 * In production you should swap this for EncryptedSharedPreferences
 * (androidx.security:security-crypto) so tokens are encrypted at rest.
 */
object TokenManager {

    private const val PREF_NAME = "healthcal_auth"
    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_REFRESH_TOKEN = "refresh_token"

    private val prefs: SharedPreferences by lazy {
        HealthCalApp.instance.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun saveTokens(accessToken: String, refreshToken: String) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .apply()
    }

    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    fun clearTokens() {
        prefs.edit().clear().apply()
    }

    fun hasTokens(): Boolean = getAccessToken() != null

    /** Extracts the authenticated user's UUID (`sub` claim) from the stored Supabase JWT. */
    fun getUserId(): String? {
        val token = getAccessToken() ?: return null
        val parts = token.split('.')
        if (parts.size < 2) return null
        return try {
            val payloadBytes = Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            val payloadJson = Json.parseToJsonElement(String(payloadBytes, Charsets.UTF_8)).jsonObject
            payloadJson["sub"]?.jsonPrimitive?.contentOrNull
        } catch (_: Exception) {
            null
        }
    }
}
