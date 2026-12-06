package com.example.healthcal.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Serializable
data class UserProfile(
    val id: String? = null,
    val nama: String? = null,
    val email: String? = null,
    @SerialName("target_kalori") val targetKalori: Int? = 2000,
    @SerialName("jenis_kelamin") val jenisKelamin: String? = null, // "Laki-laki" / "Perempuan"
    @SerialName("tanggal_lahir") val tanggalLahir: String? = null, // "yyyy-MM-dd"
    @SerialName("tinggi_badan") val tinggiBadan: Double? = null,
    @SerialName("berat_badan") val beratBadan: Double? = null,
    @SerialName("aktivitas_harian") val aktivitasHarian: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null
) {
    val bmi: Double?
        get() {
            val weight = beratBadan ?: return null
            val height = tinggiBadan ?: return null
            if (height <= 0.0 || weight <= 0.0) return null
            val heightInMeters = height / 100.0
            return weight / (heightInMeters * heightInMeters)
        }

    val bmiCategory: String
        get() {
            val b = bmi ?: return "—"
            return when {
                b < 18.5 -> "Kurus"
                b < 25.0 -> "Normal / Sehat"
                b < 30.0 -> "Kelebihan Berat"
                else -> "Obesitas"
            }
        }

    val age: Int?
        get() {
            val dob = tanggalLahir ?: return null
            return try {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val birthDate = sdf.parse(dob) ?: return null
                val dobCal = Calendar.getInstance().apply { time = birthDate }
                val today = Calendar.getInstance()
                var diff = today.get(Calendar.YEAR) - dobCal.get(Calendar.YEAR)
                if (today.get(Calendar.DAY_OF_YEAR) < dobCal.get(Calendar.DAY_OF_YEAR)) {
                    diff--
                }
                diff.coerceAtLeast(0)
            } catch (_: Exception) {
                null
            }
        }

    val formattedBirthDate: String
        get() {
            val dob = tanggalLahir ?: return "—"
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val date = inputFormat.parse(dob) ?: return dob
                val outputFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
                outputFormat.format(date)
            } catch (_: Exception) {
                dob
            }
        }

    val activityLevelTitle: String
        get() {
            val act = aktivitasHarian.orEmpty()
            return when {
                act.contains("Minim", ignoreCase = true) -> "Aktivitas Minim"
                act.contains("Ringan", ignoreCase = true) -> "Aktivitas Ringan"
                act.contains("Berat", ignoreCase = true) -> "Aktivitas Berat"
                else -> "Aktivitas Sedang"
            }
        }

    val activityLevelDescription: String
        get() {
            val act = aktivitasHarian.orEmpty()
            return when {
                act.contains("Minim", ignoreCase = true) -> "Banyak duduk, jarang atau hampir tidak berolahraga"
                act.contains("Ringan", ignoreCase = true) -> "Olahraga santai atau jalan kaki 1–2 hari per minggu"
                act.contains("Berat", ignoreCase = true) -> "Latihan intensif & fisik berat 6–7 hari per minggu"
                else -> "Latihan 3–5 hari per minggu, pekerjaan kantor aktif"
            }
        }
}
