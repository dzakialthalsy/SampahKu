package com.example.sampahku.feature.laporan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sampahku.core.data.pesanRamah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class DetailLaporanViewModel(
    private val repository: LaporanRepository = LaporanRepository()
) : ViewModel() {

    private val _detailState = MutableStateFlow<UiState<Laporan>>(UiState.Loading)
    val detailState: StateFlow<UiState<Laporan>> = _detailState.asStateFlow()

    private val _sedangMenghapus = MutableStateFlow(false)
    val sedangMenghapus: StateFlow<Boolean> = _sedangMenghapus.asStateFlow()

    private val _terhapus = MutableStateFlow(false)
    val terhapus: StateFlow<Boolean> = _terhapus.asStateFlow()

    private val _pesanError = MutableStateFlow<String?>(null)
    val pesanError: StateFlow<String?> = _pesanError.asStateFlow()

    private var idTermuat: Long? = null

    fun muatLaporan(id: Long, ulangi: Boolean = false) {
        if (idTermuat == id && !ulangi) return
        idTermuat = id
        viewModelScope.launch {
            _detailState.value = UiState.Loading
            repository.ambilLaporan(id)
                .catch { e -> _detailState.value = UiState.Error(e.pesanRamah()) }
                .collect { laporan -> _detailState.value = UiState.Success(laporan) }
        }
    }

    fun milikSaya(laporan: Laporan): Boolean = laporan.userId == repository.idPengguna()

    fun hapusLaporan() {
        val laporan = (_detailState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _sedangMenghapus.value = true
            repository.hapusLaporan(laporan)
                .catch { e ->
                    _sedangMenghapus.value = false
                    _pesanError.value = e.pesanRamah()
                }
                .collect {
                    _sedangMenghapus.value = false
                    _terhapus.value = true
                }
        }
    }

    fun pesanErrorSudahTampil() {
        _pesanError.value = null
    }
}
