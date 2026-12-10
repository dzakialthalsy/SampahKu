package com.example.sampahku.feature.jemput

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sampahku.core.data.pesanRamah
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * state layar form booking penjemputan
 * semua isian disimpan di sini supaya tidak hilang saat rotasi
 */
data class FormJemputUiState(
    /** tanggal terpilih dalam milidetik UTC jam 00.00 (dari DatePicker), null kalau belum dipilih*/
    val tanggalUtc: Long? = null,
    val alamat: String = "",
    val jenisSampah: String? = null,
    val catatan: String = "",
    val sedangMenyimpan: Boolean = false,
    val pesanError: String? = null,
    val tersimpan: Boolean = false
)

class BookingJemputViewModel(
    private val repository: JemputRepository = JemputRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormJemputUiState())
    val uiState: StateFlow<FormJemputUiState> = _uiState.asStateFlow()

    fun pilihTanggal(tanggalUtc: Long) {
        _uiState.update { it.copy(tanggalUtc = tanggalUtc, pesanError = null) }
    }

    fun ubahAlamat(teks: String) {
        _uiState.update { it.copy(alamat = teks.take(BATAS_ALAMAT), pesanError = null) }
    }

    fun pilihJenis(jenis: String) {
        _uiState.update { it.copy(jenisSampah = jenis, pesanError = null) }
    }

    fun ubahCatatan(teks: String) {
        _uiState.update { it.copy(catatan = teks.take(BATAS_CATATAN), pesanError = null) }
    }

    fun pesan() {
        val state = _uiState.value
        val tanggal = state.tanggalUtc
        val jenis = state.jenisSampah
        val alamat = state.alamat.trim()

        // lewat validasi, Kalau salah data tidak dikirim ke Supabase
        val pesanValidasi = when {
            tanggal == null -> "Pilih tanggal penjemputan dulu."
            !TanggalJemput.bolehDipilih(tanggal) ->
                "Tanggal paling cepat besok dan paling lambat 30 hari dari hari ini."
            alamat.isEmpty() -> "Alamat wajib diisi."
            alamat.length < MIN_ALAMAT -> "Alamat terlalu pendek, minimal 10 karakter."
            jenis == null -> "Pilih jenis sampah dulu."
            else -> null
        }
        if (pesanValidasi != null || tanggal == null || jenis == null) {
            _uiState.update { it.copy(pesanError = pesanValidasi) }
            return
        }

        val jadwalBaru = PenjemputanBaru(
            tanggal = TanggalJemput.keFormatDatabase(tanggal),
            alamat = alamat,
            jenisSampah = jenis,
            catatan = state.catatan.trim().ifBlank { null }
        )

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true, pesanError = null) }
            try {
                repository.pesan(jadwalBaru)
                _uiState.update { it.copy(sedangMenyimpan = false, tersimpan = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMenyimpan = false, pesanError = e.pesanRamah()) }
            }
        }
    }

    /** dipanggil layar setelah pindah ke daftar supaya navigasi tidak terulang */
    fun navigasiSelesai() {
        _uiState.update { it.copy(tersimpan = false) }
    }

    companion object {
        const val MIN_ALAMAT = 10
        const val BATAS_ALAMAT = 200
        const val BATAS_CATATAN = 200
    }
}
