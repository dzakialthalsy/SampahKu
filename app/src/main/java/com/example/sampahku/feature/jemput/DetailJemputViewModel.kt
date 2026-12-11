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

/** state layar detail jadwal */
data class DetailJemputUiState(
    val jadwal: Penjemputan? = null,
    val sedangMemuat: Boolean = true,
    val sedangMembatalkan: Boolean = false,
    val pesanError: String? = null,
    /** true sesaat setelah berhasil dibatalkan, supaya layar daftar jemput diberi tahu. */
    val baruDibatalkan: Boolean = false
)

class DetailJemputViewModel(
    private val repository: JemputRepository = JemputRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailJemputUiState())
    val uiState: StateFlow<DetailJemputUiState> = _uiState.asStateFlow()

    private var idTermuat: Long? = null

    /** ulangi = true dipakai tombol "Coba lagi". Tanpa itu rotasi tidak memuat ulang */
    fun muat(id: Long, ulangi: Boolean = false) {
        if (idTermuat == id && !ulangi) return
        idTermuat = id
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val jadwal = repository.ambilSatu(id)
                _uiState.update { it.copy(jadwal = jadwal, sedangMemuat = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = e.pesanRamah()) }
            }
        }
    }

    /** hanya boleh dibata;lam bila status masih Menunggu */
    fun bisaDibatalkan(): Boolean =
        _uiState.value.jadwal?.status == JemputRepository.STATUS_MENUNGGU

    fun batalkan() {
        val jadwal = _uiState.value.jadwal ?: return
        if (!bisaDibatalkan()) return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMembatalkan = true, pesanError = null) }
            try {
                val hasil = repository.batalkan(jadwal.id)
                _uiState.update {
                    it.copy(jadwal = hasil, sedangMembatalkan = false, baruDibatalkan = true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMembatalkan = false, pesanError = e.pesanRamah()) }
            }
        }
    }

    fun pemberitahuanTerkirim() {
        _uiState.update { it.copy(baruDibatalkan = false) }
    }
}
