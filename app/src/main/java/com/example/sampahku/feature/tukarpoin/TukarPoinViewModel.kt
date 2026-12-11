package com.example.sampahku.feature.tukarpoin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sampahku.core.data.pesanRamah
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ViewModel fitur Tukar Poin. Pemilik: Anggota 4.
// Data disimpan di ViewModel, jadi list tidak hilang saat layar diputar.

// ---------------------------------------------------------------------
// Layar A: Katalog hadiah (LazyVerticalGrid)
// ---------------------------------------------------------------------

data class KatalogUiState(
    val daftarHadiah: List<Hadiah> = emptyList(),
    val sisaPoin: Int = 0,
    val sedangMemuat: Boolean = false,
    val pesanError: String? = null
)

class KatalogHadiahViewModel(
    private val repository: TukarPoinRepository = TukarPoinRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(KatalogUiState())
    val uiState: StateFlow<KatalogUiState> = _uiState.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val daftar = repository.ambilKatalog()
                val poin = repository.hitungSisaPoin()
                _uiState.update {
                    it.copy(daftarHadiah = daftar, sisaPoin = poin, sedangMemuat = false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = e.pesanRamah()) }
            }
        }
    }
}

// ---------------------------------------------------------------------
// Layar B: Detail hadiah + tombol tukar + riwayat tukar hadiah itu
// ---------------------------------------------------------------------

data class DetailHadiahUiState(
    val hadiah: Hadiah? = null,
    val sisaPoin: Int = 0,
    val riwayat: List<Penukaran> = emptyList(),
    val sedangMemuat: Boolean = true,
    val sedangMenukar: Boolean = false,
    /** Pesan singkat untuk Snackbar. */
    val pesan: String? = null,
    /** true setelah penukaran berhasil, supaya katalog ikut memuat ulang poin dan stok. */
    val adaPenukaranBaru: Boolean = false
) {
    val poinCukup: Boolean get() = hadiah != null && sisaPoin >= hadiah.poinDibutuhkan
    val stokAda: Boolean get() = (hadiah?.stok ?: 0) > 0
}

class DetailHadiahViewModel(
    private val repository: TukarPoinRepository = TukarPoinRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailHadiahUiState())
    val uiState: StateFlow<DetailHadiahUiState> = _uiState.asStateFlow()

    private var idHadiah: Long? = null

    /**
     * Dipanggil layar dengan id dari route DetailHadiahRoute.
     * Saat layar diputar, data sudah ada sehingga tidak dimuat ulang.
     */
    fun mulai(id: Long) {
        if (idHadiah == id) return
        idHadiah = id
        muat()
    }

    fun muat() {
        val id = idHadiah ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true) }
            try {
                val hadiah = repository.ambilHadiah(id)
                val poin = repository.hitungSisaPoin()
                val riwayat = repository.ambilRiwayat(idHadiah = id)
                _uiState.update {
                    it.copy(hadiah = hadiah, sisaPoin = poin, riwayat = riwayat, sedangMemuat = false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesan = e.pesanRamah()) }
            }
        }
    }

    fun tukar() {
        val state = _uiState.value
        val hadiah = state.hadiah ?: return
        when {
            !state.stokAda -> {
                _uiState.update { it.copy(pesan = "Stok hadiah habis.") }
                return
            }
            !state.poinCukup -> {
                val kurang = hadiah.poinDibutuhkan - state.sisaPoin
                _uiState.update { it.copy(pesan = "Poin kurang $kurang lagi. Yuk setor sampah dulu!") }
                return
            }
        }
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenukar = true) }
            try {
                repository.tukar(hadiah)
                _uiState.update {
                    it.copy(
                        sedangMenukar = false,
                        adaPenukaranBaru = true,
                        pesan = "Berhasil menukar ${hadiah.nama}!"
                    )
                }
                muat() // perbarui stok, sisa poin, dan riwayat
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMenukar = false, pesan = e.pesanRamah()) }
            }
        }
    }

    fun pesanSudahTampil() {
        _uiState.update { it.copy(pesan = null) }
    }
}

// ---------------------------------------------------------------------
// Layar C: Semua riwayat penukaran (LazyColumn)
// ---------------------------------------------------------------------

data class RiwayatTukarUiState(
    val riwayat: List<Penukaran> = emptyList(),
    val sedangMemuat: Boolean = false,
    val pesanError: String? = null
)

class RiwayatTukarViewModel(
    private val repository: TukarPoinRepository = TukarPoinRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RiwayatTukarUiState())
    val uiState: StateFlow<RiwayatTukarUiState> = _uiState.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val riwayat = repository.ambilRiwayat()
                _uiState.update { it.copy(riwayat = riwayat, sedangMemuat = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = e.pesanRamah()) }
            }
        }
    }
}
