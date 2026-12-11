package com.example.sampahku.feature.auth

import com.example.sampahku.core.data.SupabaseProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.exceptions.HttpRequestException
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Semua urusan login, register, logout, dan sesi lewat Supabase Auth. */
class AuthRepository(
    private val supabase: SupabaseClient = SupabaseProvider.client
) {

    /** Status sesi: Initializing, Authenticated, NotAuthenticated, atau RefreshFailure. */
    val statusSesi: StateFlow<SessionStatus>
        get() = supabase.auth.sessionStatus

    suspend fun login(email: String, password: String) {
        supabase.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    /**
     * Mendaftarkan akun baru. Nama disimpan di metadata pengguna, lalu trigger
     * database menyalinnya ke tabel profiles.
     *
     * @return true bila langsung login (konfirmasi email dimatikan di Supabase),
     *         false bila pengguna harus konfirmasi email dulu.
     */
    suspend fun register(nama: String, email: String, password: String): Boolean {
        supabase.auth.signUpWith(Email) {
            this.email = email
            this.password = password
            data = buildJsonObject { put("nama", nama) }
        }
        return supabase.auth.currentSessionOrNull() != null
    }

    suspend fun logout() {
        val auth = supabase.auth
        val selesai = try {
            withTimeoutOrNull(4_000L) { auth.signOut() } != null
        } catch (_: HttpRequestException) {
            false
        }

        // Sesi di perangkat tetap dihapus saat server tidak bisa dihubungi.
        if (!selesai) auth.clearSession()
    }

    fun idPengguna(): String? = supabase.auth.currentUserOrNull()?.id

    fun emailPengguna(): String? = supabase.auth.currentUserOrNull()?.email
}
