package com.example.sampahku.feature.jemput

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Model tabel `penjemputan` (lihat supabase/schema.sql). Pemilik: Anggota 3.

/** Satu baris hasil SELECT dari tabel penjemputan (Read). */
@Serializable
data class Penjemputan(
    val id: Long,
    @SerialName("user_id") val userId: String,
    /** Format tanggal dari database: "yyyy-MM-dd", contoh "2026-12-05". */
    val tanggal: String,
    val alamat: String,
    @SerialName("jenis_sampah") val jenisSampah: String,
    val catatan: String? = null,
    val status: String,
    @SerialName("created_at") val createdAt: String
)

/** Data untuk INSERT ke tabel penjemputan (Create). */
@Serializable
data class PenjemputanBaru(
    /** Kirim dengan format "yyyy-MM-dd". */
    val tanggal: String,
    val alamat: String,
    @SerialName("jenis_sampah") val jenisSampah: String,
    val catatan: String? = null
)
