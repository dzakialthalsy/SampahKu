package com.example.sampahku.feature.tukarpoin

import com.example.sampahku.core.data.SupabaseProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order

/**
 * Akses tabel `hadiah` dan `penukaran`. Pemilik: Anggota 4.
 * Semua fungsi suspend, dipanggil dari ViewModel di dalam viewModelScope.launch (coroutine).
 */
class TukarPoinRepository(
    private val supabase: SupabaseClient = SupabaseProvider.client
) {

    /** READ: SELECT * FROM hadiah ORDER BY poin_dibutuhkan */
    suspend fun ambilKatalog(): List<Hadiah> =
        supabase.from(TABEL_HADIAH).select {
            order("poin_dibutuhkan", Order.ASCENDING)
        }.decodeList<Hadiah>()

    /** READ: SELECT * FROM hadiah WHERE id = [id] */
    suspend fun ambilHadiah(id: Long): Hadiah =
        supabase.from(TABEL_HADIAH).select {
            filter { eq("id", id) }
        }.decodeSingle<Hadiah>()

    /**
     * Sisa poin = total poin dari tabel setoran - total poin_dipakai dari tabel penukaran.
     * RLS membuat kedua SELECT ini hanya mengembalikan baris milik pengguna yang login.
     */
    suspend fun hitungSisaPoin(): Int {
        val poinMasuk = supabase.from(TABEL_SETORAN)
            .select(Columns.list("poin"))
            .decodeList<PoinSetoran>()
            .sumOf { it.poin }
        val poinKeluar = supabase.from(TABEL_PENUKARAN)
            .select(Columns.list("poin_dipakai"))
            .decodeList<PoinPenukaran>()
            .sumOf { it.poinDipakai }
        return poinMasuk - poinKeluar
    }

    /**
     * READ dengan join: riwayat penukaran beserta nama hadiahnya, terbaru di atas.
     * Bila [idHadiah] diisi, hanya riwayat untuk hadiah itu.
     */
    suspend fun ambilRiwayat(idHadiah: Long? = null): List<Penukaran> =
        supabase.from(TABEL_PENUKARAN).select(Columns.raw("*, hadiah(nama, gambar_url)")) {
            if (idHadiah != null) filter { eq("hadiah_id", idHadiah) }
            order("created_at", Order.DESCENDING)
        }.decodeList<Penukaran>()

    /**
     * CREATE: INSERT INTO penukaran (hadiah_id, poin_dipakai).
     * user_id, status, dan created_at diisi otomatis oleh database.
     * Trigger di database memeriksa ulang poin dan stok, lalu mengurangi stok hadiah.
     */
    suspend fun tukar(hadiah: Hadiah) {
        supabase.from(TABEL_PENUKARAN).insert(
            PenukaranBaru(hadiahId = hadiah.id, poinDipakai = hadiah.poinDibutuhkan)
        )
    }

    private companion object {
        const val TABEL_HADIAH = "hadiah"
        const val TABEL_PENUKARAN = "penukaran"
        const val TABEL_SETORAN = "setoran"
    }
}
