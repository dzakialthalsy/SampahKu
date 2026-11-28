package com.example.sampahku.feature.setoran

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Model tabel `setoran` (lihat supabase/schema.sql). Pemilik: Anggota 1.

/** Satu baris hasil SELECT dari tabel setoran (Read). */
@Serializable
data class Setoran(
    val id: Long,
    @SerialName("user_id") val userId: String,
    @SerialName("jenis_sampah") val jenisSampah: String,
    @SerialName("berat_kg") val beratKg: Double,
    val poin: Int,
    val catatan: String? = null,
    @SerialName("created_at") val createdAt: String
)

/**
 * Data untuk INSERT ke tabel setoran (Create).
 * id, user_id, dan created_at diisi otomatis oleh database.
 */
@Serializable
data class SetoranBaru(
    @SerialName("jenis_sampah") val jenisSampah: String,
    @SerialName("berat_kg") val beratKg: Double,
    val poin: Int,
    val catatan: String? = null
)
