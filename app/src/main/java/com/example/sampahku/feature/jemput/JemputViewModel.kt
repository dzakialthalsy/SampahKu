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
 * state layar jadwal saya
 */
data class JemputUiState(
    val daftar: List<Penjemputan> = emptyList(),
    val sedangMemuat: Boolean = true,
    val pesanError: String? = null
)

/**
 * viewmodel untuk menyimpan daftar jadwal sehingga saat di rotate tidak hilang
 */
class JemputViewModel(
    private val repository: JemputRepository = JemputRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(JemputUiState())
    val uiState: StateFlow<JemputUiState> = _uiState.asStateFlow()

    init {
        muat()
    }

    /** memuat jadwal penjemputan dari supabase*/
    fun muat() {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val daftar = repository.ambilSemua()
                _uiState.update { it.copy(daftar = daftar, sedangMemuat = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = e.pesanRamah()) }
            }
        }
    }
}
