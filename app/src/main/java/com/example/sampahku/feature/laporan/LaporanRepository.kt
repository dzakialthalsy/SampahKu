package com.example.sampahku.feature.laporan

import com.example.sampahku.core.data.SupabaseProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class LaporanRepository(
    private val supabase: SupabaseClient = SupabaseProvider.client
) {

    fun idPengguna(): String? = supabase.auth.currentUserOrNull()?.id

    fun ambilSemuaLaporan(): Flow<List<Laporan>> = flow {
        val hasil = supabase.from(TABEL).select {
            order("created_at", Order.DESCENDING)
        }.decodeList<Laporan>()
        emit(hasil)
    }.flowOn(Dispatchers.IO)

    fun ambilLaporan(id: Long): Flow<Laporan> = flow {
        val hasil = supabase.from(TABEL).select {
            filter { eq("id", id) }
        }.decodeSingle<Laporan>()
        emit(hasil)
    }.flowOn(Dispatchers.IO)

    fun kirimLaporan(laporan: LaporanBaru, foto: ByteArray): Flow<Laporan> = flow {
        val path = "${idPengguna()}/${System.currentTimeMillis()}.jpg"
        val bucket = supabase.storage.from(BUCKET)
        bucket.upload(path, foto) {
            contentType = ContentType.Image.JPEG
        }

        val hasil = try {
            supabase.from(TABEL).insert(laporan.copy(fotoUrl = bucket.publicUrl(path))) {
                select()
            }.decodeSingle<Laporan>()
        } catch (e: Exception) {
            runCatching { bucket.delete(path) }
            throw e
        }
        emit(hasil)
    }.flowOn(Dispatchers.IO)

    fun hapusLaporan(laporan: Laporan): Flow<Unit> = flow {
        supabase.from(TABEL).delete {
            filter { eq("id", laporan.id) }
        }
        laporan.fotoUrl
            ?.substringAfter("/$BUCKET/", missingDelimiterValue = "")
            ?.takeIf { it.isNotEmpty() }
            ?.let { supabase.storage.from(BUCKET).delete(it) }
        emit(Unit)
    }.flowOn(Dispatchers.IO)

    companion object {
        private const val TABEL = "laporan"
        private const val BUCKET = "foto-laporan"
    }
}
