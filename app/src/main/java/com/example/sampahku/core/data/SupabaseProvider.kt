package com.example.sampahku.core.data

import com.example.sampahku.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

/**
 * Satu-satunya SupabaseClient di aplikasi. Semua Repository memakai client ini:
 *   SupabaseProvider.client.from("nama_tabel")      untuk tabel (Postgrest)
 *   SupabaseProvider.client.storage.from("bucket")  untuk gambar (Storage)
 *   SupabaseProvider.client.auth                    untuk login dan sesi
 *
 * URL dan anon key dibaca dari local.properties lewat BuildConfig.
 */
object SupabaseProvider {

    val sudahDikonfigurasi: Boolean
        get() = BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_ANON_KEY.isNotBlank()

    val client: SupabaseClient by lazy {
        check(sudahDikonfigurasi) {
            "SUPABASE_URL dan SUPABASE_ANON_KEY belum diisi di local.properties"
        }
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY
        ) {
            install(Auth)
            install(Postgrest)
            install(Storage)
        }
    }
}
