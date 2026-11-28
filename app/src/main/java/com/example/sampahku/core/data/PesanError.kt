package com.example.sampahku.core.data

import io.github.jan.supabase.auth.exception.AuthErrorCode
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException

/**
 * Mengubah exception dari Supabase menjadi pesan yang mudah dipahami pengguna.
 * Pakai di blok catch ViewModel: pesanError = e.pesanRamah()
 */
fun Throwable.pesanRamah(): String = when (this) {
    is AuthRestException -> when (errorCode) {
        AuthErrorCode.InvalidCredentials -> "Email atau password salah."
        AuthErrorCode.UserAlreadyExists, AuthErrorCode.EmailExists ->
            "Email ini sudah terdaftar. Silakan login."
        AuthErrorCode.WeakPassword -> "Password terlalu lemah. Gunakan minimal 6 karakter."
        AuthErrorCode.EmailNotConfirmed ->
            "Email belum dikonfirmasi. Buka email dari Supabase lalu klik tautan konfirmasi."
        AuthErrorCode.OverEmailSendRateLimit, AuthErrorCode.OverRequestRateLimit ->
            "Terlalu banyak percobaan. Tunggu beberapa menit lalu coba lagi."
        else -> description ?: error
    }
    is HttpRequestException -> "Tidak bisa terhubung ke server. Periksa koneksi internet."
    is RestException -> description ?: error
    else -> message ?: "Terjadi kesalahan. Coba lagi."
}
