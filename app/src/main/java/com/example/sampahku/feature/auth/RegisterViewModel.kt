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

/** Hasil register yang dikirim ke halaman berikutnya. */
data class HasilRegister(
    val email: String,
    /** true: langsung masuk Home. false: harus konfirmasi email lalu login. */
    val langsungLogin: Boolean
)

data class RegisterUiState(
    val nama: String = "",
    val email: String = "",
    val password: String = "",
    val konfirmasiPassword: String = "",
    val sedangMemuat: Boolean = false,
    val pesanError: String? = null,
    val hasil: HasilRegister? = null
)

class RegisterViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun ubahNama(nilai: String) = _uiState.update { it.copy(nama = nilai, pesanError = null) }
    fun ubahEmail(nilai: String) = _uiState.update { it.copy(email = nilai.trim(), pesanError = null) }
    fun ubahPassword(nilai: String) = _uiState.update { it.copy(password = nilai, pesanError = null) }
    fun ubahKonfirmasiPassword(nilai: String) =
        _uiState.update { it.copy(konfirmasiPassword = nilai, pesanError = null) }

    fun register() {
        val state = _uiState.value
        val pesanValidasi = when {
            state.nama.isBlank() -> "Nama wajib diisi."
            !Patterns.EMAIL_ADDRESS.matcher(state.email).matches() -> "Format email tidak valid."
            state.password.length < 6 -> "Password minimal 6 karakter."
            state.password != state.konfirmasiPassword -> "Konfirmasi password tidak sama."
            else -> null
        }
        if (pesanValidasi != null) {
            _uiState.update { it.copy(pesanError = pesanValidasi) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val langsungLogin = repository.register(state.nama.trim(), state.email, state.password)
                _uiState.update {
                    it.copy(sedangMemuat = false, hasil = HasilRegister(state.email, langsungLogin))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = e.pesanRamah()) }
            }
        }
    }

    fun navigasiSelesai() {
        _uiState.update { it.copy(hasil = null) }
    }
}
