package com.example.healthcal.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DrinkLog(
    val id: Long,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("nama_minuman") val namaMinuman: String,
    val kategori: String,
    val volume: Double,
    val kalori: Double = 0.0,
    @SerialName("waktu_konsumsi") val waktuKonsumsi: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class NewDrinkLog(
    @SerialName("nama_minuman") val namaMinuman: String,
    val kategori: String,
    val volume: Double,
    val kalori: Double,
    @SerialName("waktu_konsumsi") val waktuKonsumsi: String
)

@Serializable
data class UpdateDrinkLog(
    @SerialName("nama_minuman") val namaMinuman: String,
    val kategori: String,
    val volume: Double,
    val kalori: Double
)