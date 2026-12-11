package com.example.sampahku.feature.profil

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sampahku.core.data.GambarUtils
import com.example.sampahku.core.data.pesanRamah
import com.example.sampahku.feature.auth.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfilUiState(
    val profil: Profil? = null,
    val email: String = "",
    val namaInput: String = "",
    val sedangMemuat: Boolean = true,
    val sedangMenyimpan: Boolean = false,
    val sedangMengunggah: Boolean = false,
    val sedangKeluar: Boolean = false,
    /** Pesan singkat untuk Snackbar, contohnya "Nama disimpan". */
    val pesan: String? = null
)

/**
 * AndroidViewModel dipakai karena perlu Context untuk membaca gambar dari galeri.
 * Data tetap ada saat layar diputar karena ViewModel tidak ikut dibuat ulang.
 */
class ProfilViewModel(application: Application) : AndroidViewModel(application) {

    private val profilRepository = ProfilRepository()
    private val authRepository = AuthRepository()

    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    init {
        muatProfil()
    }

    fun muatProfil() {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true) }
            try {
                val profil = profilRepository.ambilProfil()
                _uiState.update {
                    it.copy(
                        profil = profil,
                        email = profilRepository.emailPengguna(),
                        namaInput = profil.nama,
                        sedangMemuat = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesan = e.pesanRamah()) }
            }
        }
    }

    fun ubahNamaInput(nilai: String) {
        _uiState.update { it.copy(namaInput = nilai) }
    }

    fun simpanNama() {
        val nama = _uiState.value.namaInput.trim()
        if (nama.isEmpty()) {
            _uiState.update { it.copy(pesan = "Nama tidak boleh kosong.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true) }
            try {
                profilRepository.ubahNama(nama)
                _uiState.update {
                    it.copy(
                        profil = it.profil?.copy(nama = nama),
                        sedangMenyimpan = false,
                        pesan = "Nama berhasil disimpan."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMenyimpan = false, pesan = e.pesanRamah()) }
            }
        }
    }

    /** Dipanggil setelah pengguna memilih foto dari Photo Picker. */
    fun unggahFoto(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMengunggah = true) }
            try {
                val gambar = GambarUtils.bacaSebagaiJpeg(getApplication(), uri)
                val url = profilRepository.unggahFoto(gambar)
                _uiState.update {
                    it.copy(
                        profil = it.profil?.copy(fotoUrl = url),
                        sedangMengunggah = false,
                        pesan = "Foto profil berhasil diunggah."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMengunggah = false, pesan = e.pesanRamah()) }
            }
        }
    }

    /** Setelah logout, SampahKuApp otomatis membuka halaman Login. */
    fun logout() {
        if (_uiState.value.sedangKeluar) return
        _uiState.update { it.copy(sedangKeluar = true, pesan = null) }
        viewModelScope.launch {
            try {
                authRepository.logout()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangKeluar = false, pesan = e.pesanRamah()) }
            }
        }
    }

    fun pesanSudahTampil() {
        _uiState.update { it.copy(pesan = null) }
    }
}
