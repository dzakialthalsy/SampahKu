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

/** state layar a (riwayat setoran). */
data class SetoranUiState(
    val daftar: List<Setoran> = emptyList(),
    val totalPoin: Int = 0,
    val totalBeratKg: Double = 0.0,
    val sedangMemuat: Boolean = true,
    val pesanError: String? = null
)

class SetoranViewModel(
    private val repository: SetoranRepository = SetoranRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SetoranUiState())
    val uiState: StateFlow<SetoranUiState> = _uiState.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val daftar = repository.ambilSemua()
                _uiState.update {
                    it.copy(
                        daftar = daftar,
                        totalPoin = daftar.sumOf { s -> s.poin },
                        totalBeratKg = daftar.sumOf { s -> s.beratKg },
                        sedangMemuat = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = e.pesanRamah()) }
            }
        }
    }
}
