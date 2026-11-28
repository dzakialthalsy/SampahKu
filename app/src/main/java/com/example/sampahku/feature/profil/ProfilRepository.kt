package com.example.sampahku.feature.profil

import com.example.sampahku.core.data.SupabaseProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType

/**
 * Akses tabel `profiles` dan bucket Storage `foto-profil`.
 * Berkas ini juga contoh pola Repository untuk fitur anggota:
 * Read (select), Update, dan unggah gambar ke Cloud Storage.
 */
class ProfilRepository(
    private val supabase: SupabaseClient = SupabaseProvider.client
) {

    private fun idPengguna(): String =
        supabase.auth.currentUserOrNull()?.id ?: error("Sesi habis, silakan login lagi.")

    fun emailPengguna(): String = supabase.auth.currentUserOrNull()?.email.orEmpty()

    /** READ: SELECT * FROM profiles WHERE id = <id pengguna> */
    suspend fun ambilProfil(): Profil =
        supabase.from(TABEL).select {
            filter { eq("id", idPengguna()) }
        }.decodeSingle<Profil>()

    /** UPDATE profiles SET nama = ... WHERE id = <id pengguna> */
    suspend fun ubahNama(nama: String) {
        supabase.from(TABEL).update({ set("nama", nama) }) {
            filter { eq("id", idPengguna()) }
        }
    }

    /**
     * Mengunggah foto ke Storage, lalu menyimpan URL publiknya di kolom foto_url.
     * File disimpan di folder milik pengguna: foto-profil/<id pengguna>/<waktu>.jpg
     *
     * @return URL publik foto yang bisa langsung ditampilkan dengan AsyncImage.
     */
    suspend fun unggahFoto(gambarJpeg: ByteArray): String {
        val path = "${idPengguna()}/${System.currentTimeMillis()}.jpg"
        val bucket = supabase.storage.from(BUCKET)

        bucket.upload(path, gambarJpeg) {
            contentType = ContentType.Image.JPEG
        }
        val urlPublik = bucket.publicUrl(path)

        supabase.from(TABEL).update({ set("foto_url", urlPublik) }) {
            filter { eq("id", idPengguna()) }
        }
        return urlPublik
    }

    private companion object {
        const val TABEL = "profiles"
        const val BUCKET = "foto-profil"
    }
}
