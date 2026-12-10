package com.example.sampahku.feature.setoran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sampahku.core.data.pesanRamah
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** state layar c (detail setoran). */
data class DetailSetoranUiState(
    val setoran: Setoran? = null,
    val sedangMemuat: Boolean = true,
    val sedangMenghapus: Boolean = false,
    val pesanError: String? = null,
    val terhapus: Boolean = false
)

class DetailSetoranViewModel(
    private val repository: SetoranRepository = SetoranRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailSetoranUiState())
    val uiState: StateFlow<DetailSetoranUiState> = _uiState.asStateFlow()

    private var idTermuat: Long? = null

    /** [ulangi] = true dipakai tombol "Coba lagi". Tanpa itu, rotasi tidak memuat ulang. */
    fun muat(id: Long, ulangi: Boolean = false) {
        if (idTermuat == id && !ulangi) return
        idTermuat = id
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val setoran = repository.ambilSatu(id)
                _uiState.update { it.copy(setoran = setoran, sedangMemuat = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = e.pesanRamah()) }
            }
        }
    }

    fun hapus() {
        val state = _uiState.value
        val setoran = state.setoran ?: return

        // PERBAIKAN: sama seperti simpan(). Tombol "Hapus" di dialog yang ditekan
        // dua kali tidak boleh menghapus dua kali dan menutup dua layar sekaligus.
        if (state.sedangMenghapus) return
        _uiState.update { it.copy(sedangMenghapus = true, pesanError = null) }

        viewModelScope.launch {
            try {
                repository.hapus(setoran.id)
                // sedangMenghapus dibiarkan true sampai layar ditutup
                _uiState.update { it.copy(terhapus = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMenghapus = false, pesanError = e.pesanRamah()) }
            }
        }
    }

    fun navigasiSelesai() {
        _uiState.update { it.copy(terhapus = false) }
    }
}
