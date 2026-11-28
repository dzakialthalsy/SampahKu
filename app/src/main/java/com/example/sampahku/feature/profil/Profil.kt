package com.example.sampahku.feature.profil

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Satu baris dari tabel `profiles`. Dibuat otomatis oleh trigger saat register. */
@Serializable
data class Profil(
    val id: String,
    val nama: String = "",
    @SerialName("foto_url") val fotoUrl: String? = null
)
