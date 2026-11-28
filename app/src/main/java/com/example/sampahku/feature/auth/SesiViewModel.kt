package com.example.sampahku.feature.auth

import androidx.lifecycle.ViewModel
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.StateFlow

/**
 * Memantau status sesi untuk seluruh aplikasi:
 * menentukan halaman awal (Login atau Home) dan mengembalikan pengguna
 * ke Login setelah logout atau sesi habis.
 */
class SesiViewModel(
    repository: AuthRepository = AuthRepository()
) : ViewModel() {
    val statusSesi: StateFlow<SessionStatus> = repository.statusSesi
}
