package com.example.sampahku.feature.setoran

import com.example.sampahku.core.data.SupabaseProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.RpcMethod
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * PERBAIKAN [P3]: hasil fungsi database ringkasan_setoran().
 * Total dihitung oleh database dari SEMUA baris milik pengguna,
 * jadi tidak terpotong batas 1.000 baris per respons Supabase.
 */
@Serializable
data class RingkasanSetoran(
    @SerialName("total_poin") val totalPoin: Long = 0,
    @SerialName("total_berat") val totalBeratKg: Double = 0.0,
    @SerialName("jumlah_setoran") val jumlahSetoran: Long = 0
)

class SetoranRepository(
    private val supabase: SupabaseClient = SupabaseProvider.client
) {

    /**
     * READ per halaman (PERBAIKAN [P3]):
     * SELECT * FROM setoran ORDER BY created_at DESC, id DESC
     * OFFSET [mulai] LIMIT [jumlah]
     * Urutan kedua (id) menjaga urutan tetap sama bila dua setoran punya waktu yang sama.
     */
    suspend fun ambilHalaman(mulai: Long, jumlah: Int): List<Setoran> =
        supabase.from(TABEL).select {
            order("created_at", Order.DESCENDING)
            order("id", Order.DESCENDING)
            range(mulai, mulai + jumlah - 1)
        }.decodeList<Setoran>()

    /**
     * READ ringkasan (PERBAIKAN [P3]): memanggil fungsi SQL ringkasan_setoran()
     * lewat RPC. Fungsi ini dibuat Dzaki di SQL Editor Supabase (lihat modul).
     */
    suspend fun ambilRingkasan(): RingkasanSetoran =
        supabase.postgrest.rpc("ringkasan_setoran") {
            method = RpcMethod.GET
        }.decodeSingleOrNull<RingkasanSetoran>() ?: RingkasanSetoran()

    /** READ satu baris: SELECT * FROM setoran WHERE id = ... */
    suspend fun ambilSatu(id: Long): Setoran =
        supabase.from(TABEL).select {
            filter { eq("id", id) }
        }.decodeSingle<Setoran>()

    /** CREATE: id, user_id, dan created_at diisi otomatis oleh database. */
    suspend fun tambah(data: SetoranBaru) {
        supabase.from(TABEL).insert(data)
    }

    /** DELETE (opsional, nilai tambah): DELETE FROM setoran WHERE id = ... */
    suspend fun hapus(id: Long) {
        supabase.from(TABEL).delete {
            filter { eq("id", id) }
        }
    }

    private companion object {
        const val TABEL = "setoran"
    }
}
