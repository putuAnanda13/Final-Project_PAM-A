package com.example.healthcal.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WorkoutLog(
    val id: Long,
    @SerialName("nama_aktivitas") val activityName: String,
    val intensitas: String,
    @SerialName("durasi_menit") val durationMinutes: Int,
    @SerialName("kalori_terbakar") val caloriesBurned: Double,
    val catatan: String? = null,
    @SerialName("tanggal_aktivitas") val activityDate: String,
    @SerialName("created_at") val createdAt: String
)

@Serializable
data class NewWorkoutLog(
    @SerialName("nama_aktivitas") val activityName: String,
    val intensitas: String,
    @SerialName("durasi_menit") val durationMinutes: Int,
    @SerialName("kalori_terbakar") val caloriesBurned: Double,
    val catatan: String? = null,
    @SerialName("tanggal_aktivitas") val activityDate: String
)

@Serializable
data class UpdateWorkoutLog(
    @SerialName("nama_aktivitas") val activityName: String,
    val intensitas: String,
    @SerialName("durasi_menit") val durationMinutes: Int,
    @SerialName("kalori_terbakar") val caloriesBurned: Double,
    val catatan: String? = null
)