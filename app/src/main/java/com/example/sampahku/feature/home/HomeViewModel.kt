package com.example.sampahku.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sampahku.feature.profil.Profil
import com.example.sampahku.feature.profil.ProfilRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val profil: Profil? = null
)

class HomeViewModel(
    private val profilRepository: ProfilRepository = ProfilRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    /** Dipanggil setiap Home tampil, supaya nama dan foto ikut berubah setelah edit profil. */
    fun muatProfil() {
        viewModelScope.launch {
            try {
                val profil = profilRepository.ambilProfil()
                _uiState.update { it.copy(profil = profil) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Home tetap bisa dipakai walau profil gagal dimuat
            }
        }
    }
}
