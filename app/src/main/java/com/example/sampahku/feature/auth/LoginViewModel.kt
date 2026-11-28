package com.example.sampahku.feature.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sampahku.core.data.pesanRamah
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val sedangMemuat: Boolean = false,
    val pesanError: String? = null,
    val berhasil: Boolean = false
)

class LoginViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private var emailAwalSudahDipakai = false

    /** Mengisi email dari halaman register. Hanya sekali, supaya tidak menimpa ketikan setelah layar diputar. */
    fun isiEmailAwal(email: String?) {
        if (emailAwalSudahDipakai || email.isNullOrBlank()) return
        emailAwalSudahDipakai = true
        _uiState.update { it.copy(email = email) }
    }

    fun ubahEmail(nilai: String) {
        _uiState.update { it.copy(email = nilai.trim(), pesanError = null) }
    }

    fun ubahPassword(nilai: String) {
        _uiState.update { it.copy(password = nilai, pesanError = null) }
    }

    fun login() {
        val state = _uiState.value
        val pesanValidasi = when {
            state.email.isBlank() || state.password.isBlank() -> "Email dan password wajib diisi."
            !Patterns.EMAIL_ADDRESS.matcher(state.email).matches() -> "Format email tidak valid."
            else -> null
        }
        if (pesanValidasi != null) {
            _uiState.update { it.copy(pesanError = pesanValidasi) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                repository.login(state.email, state.password)
                _uiState.update { it.copy(sedangMemuat = false, berhasil = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = e.pesanRamah()) }
            }
        }
    }

    /** Dipanggil layar setelah berpindah ke Home, supaya navigasi tidak terulang. */
    fun navigasiSelesai() {
        _uiState.update { it.copy(berhasil = false) }
    }
}
