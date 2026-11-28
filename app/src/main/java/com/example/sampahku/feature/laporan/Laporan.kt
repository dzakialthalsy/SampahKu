package com.example.sampahku.feature.laporan

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Model tabel `laporan` (lihat supabase/schema.sql). Pemilik: Anggota 2.
// Foto laporan diunggah ke bucket Storage `foto-laporan`, lalu URL publiknya
// disimpan di kolom foto_url. Contoh unggah foto ada di feature/profil/ProfilRepository.kt.

/** Satu baris hasil SELECT dari tabel laporan (Read). */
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

/** Data untuk INSERT ke tabel laporan (Create). */
@Serializable
data class LaporanBaru(
    val judul: String,
    val lokasi: String,
    val deskripsi: String? = null,
    @SerialName("foto_url") val fotoUrl: String? = null
)
