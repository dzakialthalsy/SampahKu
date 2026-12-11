package com.example.sampahku.feature.jemput

import com.example.sampahku.core.data.SupabaseProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

/**
 * Aturan RLS di schema.sql membuat user hanya membaca dan menulis jadwal miliknya
 */
class JemputRepository(
    private val supabase: SupabaseClient = SupabaseProvider.client
) {

    /** melihat semua daftar penjemputan dengan prioritas tanggal jemput terdekat*/
    suspend fun ambilSemua(): List<Penjemputan> =
        supabase.from(TABEL).select {
            order("tanggal", Order.ASCENDING)
            order("created_at", Order.DESCENDING)
        }.decodeList<Penjemputan>()

    /** melihat penjemputan dari id penjemputan */
    suspend fun ambilSatu(id: Long): Penjemputan =
        supabase.from(TABEL).select {
            filter { eq("id", id) }
        }.decodeSingle<Penjemputan>()

    /**
     * membuat penjemputan
     * id, user_id, status, dan created_at diisi otomatis oleh database
     * */
    suspend fun pesan(data: PenjemputanBaru) {
        supabase.from(TABEL).insert(data)
    }

    /**
     * membatalkan penjemputan
     */
    suspend fun batalkan(id: Long): Penjemputan {
        val hasil = supabase.from(TABEL).update({ set("status", STATUS_DIBATALKAN) }) {
            select()
            filter {
                eq("id", id)
                eq("status", STATUS_MENUNGGU)
            }
        }.decodeList<Penjemputan>()
        return hasil.firstOrNull()
            ?: error("Jadwal tidak bisa dibatalkan karena statusnya sudah bukan Menunggu")
    }

    companion object {
        private const val TABEL = "penjemputan"
        const val STATUS_MENUNGGU = "Menunggu"
        const val STATUS_DIBATALKAN = "Dibatalkan"
    }
}
