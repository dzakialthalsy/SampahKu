package com.example.sampahku.feature.laporan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sampahku.core.data.pesanRamah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class LaporanViewModel(
    private val repository: LaporanRepository = LaporanRepository()
) : ViewModel() {

    private val _laporanState = MutableStateFlow<UiState<List<Laporan>>>(UiState.Loading)
    val laporanState: StateFlow<UiState<List<Laporan>>> = _laporanState.asStateFlow()

    private val _hanyaMilikSaya = MutableStateFlow(false)
    val hanyaMilikSaya: StateFlow<Boolean> = _hanyaMilikSaya.asStateFlow()

    private val _sedangMenyegarkan = MutableStateFlow(false)
    val sedangMenyegarkan: StateFlow<Boolean> = _sedangMenyegarkan.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    private var semuaLaporan: List<Laporan> = emptyList()

    init {
        muatLaporan()
    }

    fun muatLaporan() {
        viewModelScope.launch {
            _laporanState.value = UiState.Loading
            ambilLaporan()
        }
    }

    fun segarkan() {
        viewModelScope.launch {
            _sedangMenyegarkan.value = true
            ambilLaporan()
            _sedangMenyegarkan.value = false
        }
    }

    fun ubahFilter(milikSaya: Boolean) {
        _hanyaMilikSaya.value = milikSaya
        if (_laporanState.value is UiState.Success) tampilkanLaporan()
    }

    fun milikSaya(laporan: Laporan): Boolean = laporan.userId == repository.idPengguna()

    fun terimaPesan(teks: String) {
        _pesan.value = teks
        segarkan()
    }

    fun pesanSudahTampil() {
        _pesan.value = null
    }

    private suspend fun ambilLaporan() {
        repository.ambilSemuaLaporan()
            .catch { e ->
                if (semuaLaporan.isEmpty()) {
                    _laporanState.value = UiState.Error(e.pesanRamah())
                } else {
                    _pesan.value = e.pesanRamah()
                }
            }
            .collect { daftar ->
                semuaLaporan = daftar
                tampilkanLaporan()
            }
    }

    private fun tampilkanLaporan() {
        val idSaya = repository.idPengguna()
        val daftar = if (_hanyaMilikSaya.value) {
            semuaLaporan.filter { it.userId == idSaya }
        } else {
            semuaLaporan
        }
        _laporanState.value = UiState.Success(daftar)
    }
}
