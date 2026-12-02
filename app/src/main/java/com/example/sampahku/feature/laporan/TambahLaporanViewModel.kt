package com.example.sampahku.feature.laporan

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sampahku.core.data.GambarUtils
import com.example.sampahku.core.data.pesanRamah
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormLaporanUiState(
    val judul: String = "",
    val lokasi: String = "",
    val deskripsi: String = "",
    val fotoUri: Uri? = null,
    val sedangMengirim: Boolean = false,
    val pesanError: String? = null,
    val terkirim: Boolean = false
)

class TambahLaporanViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LaporanRepository()

    private val _uiState = MutableStateFlow(FormLaporanUiState())
    val uiState: StateFlow<FormLaporanUiState> = _uiState.asStateFlow()

    fun ubahJudul(nilai: String) {
        _uiState.update { it.copy(judul = nilai.take(BATAS_JUDUL), pesanError = null) }
    }

    fun ubahLokasi(nilai: String) {
        _uiState.update { it.copy(lokasi = nilai, pesanError = null) }
    }

    fun ubahDeskripsi(nilai: String) {
        _uiState.update { it.copy(deskripsi = nilai, pesanError = null) }
    }

    fun pilihFoto(uri: Uri?) {
        if (uri != null) {
            _uiState.update { it.copy(fotoUri = uri, pesanError = null) }
        }
    }

    fun kirimLaporan() {
        val state = _uiState.value
        val fotoUri = state.fotoUri
        val pesanValidasi = when {
            fotoUri == null -> "Tambahkan foto tumpukan sampahnya dulu."
            state.judul.isBlank() -> "Judul laporan wajib diisi."
            state.lokasi.isBlank() -> "Lokasi wajib diisi."
            else -> null
        }
        if (pesanValidasi != null || fotoUri == null) {
            _uiState.update { it.copy(pesanError = pesanValidasi) }
            return
        }

        val laporanBaru = LaporanBaru(
            judul = state.judul.trim(),
            lokasi = state.lokasi.trim(),
            deskripsi = state.deskripsi.trim().ifBlank { null }
        )

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMengirim = true, pesanError = null) }
            try {
                val foto = GambarUtils.bacaSebagaiJpeg(getApplication(), fotoUri)
                repository.kirimLaporan(laporanBaru, foto).collect {
                    _uiState.update { it.copy(sedangMengirim = false, terkirim = true) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMengirim = false, pesanError = e.pesanRamah()) }
            }
        }
    }

    fun navigasiSelesai() {
        _uiState.update { it.copy(terkirim = false) }
    }

    companion object {
        const val BATAS_JUDUL = 60
    }
}
