package com.example.sampahku.feature.setoran

import com.example.sampahku.core.data.SupabaseProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

/**
 * Satu-satunya tempat fitur Setor Sampah memanggil Supabase.
 * Aturan RLS di schema.sql membuat pengguna hanya bisa membaca dan menulis setoran miliknya.
 */
class SetoranRepository(
    private val supabase: SupabaseClient = SupabaseProvider.client
) {

    /** READ: SELECT * FROM setoran ORDER BY created_at DESC (terbaru di atas). */
    suspend fun ambilSemua(): List<Setoran> =
        supabase.from(TABEL).select {
            order("created_at", Order.DESCENDING)
        }.decodeList<Setoran>()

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
