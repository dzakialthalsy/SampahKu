package com.example.sampahku.feature.laporan

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Laporan(
    val id: Long,
    @SerialName("user_id") val userId: String,
    val judul: String,
    val lokasi: String,
    val deskripsi: String? = null,
    @SerialName("foto_url") val fotoUrl: String? = null,
    val status: String,
    @SerialName("created_at") val createdAt: String
)

@Serializable
data class LaporanBaru(
    val judul: String,
    val lokasi: String,
    val deskripsi: String? = null,
    @SerialName("foto_url") val fotoUrl: String? = null
)
