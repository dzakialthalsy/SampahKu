package com.example.sampahku.feature.tukarpoin

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Model tabel `hadiah` dan `penukaran` (lihat supabase/schema.sql). Pemilik: Anggota 4.
// Sisa poin = jumlah kolom poin di tabel setoran - jumlah poin_dipakai di tabel penukaran.

/** Satu baris katalog dari tabel hadiah (Read). Isinya diatur lewat dashboard. */
@Serializable
data class Hadiah(
    val id: Long,
    val nama: String,
    val deskripsi: String? = null,
    @SerialName("poin_dibutuhkan") val poinDibutuhkan: Int,
    @SerialName("gambar_url") val gambarUrl: String? = null,
    val stok: Int
)

/** Satu baris riwayat dari tabel penukaran (Read). */
@Serializable
data class Penukaran(
    val id: Long,
    @SerialName("user_id") val userId: String,
    @SerialName("hadiah_id") val hadiahId: Long,
    @SerialName("poin_dipakai") val poinDipakai: Int,
    val status: String,
    @SerialName("created_at") val createdAt: String,
    /** Nama dan gambar hadiah, diisi lewat join: select("*, hadiah(nama, gambar_url)"). */
    val hadiah: HadiahSingkat? = null
)

/** Potongan data hadiah yang ikut di riwayat penukaran (hasil join). */
@Serializable
data class HadiahSingkat(
    val nama: String,
    @SerialName("gambar_url") val gambarUrl: String? = null
)

/** Hanya kolom poin dari tabel setoran, untuk menghitung total poin masuk. */
@Serializable
data class PoinSetoran(val poin: Int)

/** Hanya kolom poin_dipakai dari tabel penukaran, untuk menghitung poin keluar. */
@Serializable
data class PoinPenukaran(@SerialName("poin_dipakai") val poinDipakai: Int)

/** Data untuk INSERT ke tabel penukaran saat tombol "Tukar" ditekan (Create). */
@Serializable
data class PenukaranBaru(
    @SerialName("hadiah_id") val hadiahId: Long,
    @SerialName("poin_dipakai") val poinDipakai: Int
)
