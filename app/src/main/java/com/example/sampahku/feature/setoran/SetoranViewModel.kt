package com.example.sampahku.feature.setoran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sampahku.core.data.pesanRamah
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** state layar a (riwayat setoran). */
data class SetoranUiState(
    val daftar: List<Setoran> = emptyList(),
    val totalPoin: Long = 0,
    val totalBeratKg: Double = 0.0,
    /** Jumlah semua setoran di database (bukan hanya yang sudah tampil). */
    val jumlahSetoran: Long = 0,
    val sedangMemuat: Boolean = true,
    val pesanError: String? = null,
    /** PERBAIKAN [P3]: status halaman berikutnya (dimuat saat daftar digulir ke bawah). */
    val adaHalamanBerikutnya: Boolean = false,
    val sedangMemuatLagi: Boolean = false,
    val pesanErrorHalaman: String? = null
)

class SetoranViewModel(
    private val repository: SetoranRepository = SetoranRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SetoranUiState())
    val uiState: StateFlow<SetoranUiState> = _uiState.asStateFlow()

    private var jobMuat: Job? = null
    private var jobMuatLagi: Job? = null

    init {
        muat()
    }

    /**
     * Memuat ulang dari awal: ringkasan (total) dan halaman pertama riwayat.
     * Keduanya diminta bersamaan (async) supaya lebih cepat.
     */
    fun muat() {
        // Batalkan pemuatan yang masih berjalan supaya hasil lama tidak menimpa hasil baru
        jobMuat?.cancel()
        jobMuatLagi?.cancel()
        _uiState.update {
            it.copy(
                sedangMemuat = true,
                pesanError = null,
                sedangMemuatLagi = false,
                pesanErrorHalaman = null
            )
        }
        jobMuat = viewModelScope.launch {
            try {
                coroutineScope {
                    val ringkasan = async { repository.ambilRingkasan() }
                    val halaman = async { repository.ambilHalaman(mulai = 0, jumlah = UKURAN_HALAMAN) }
                    val hasilRingkasan = ringkasan.await()
                    val hasilHalaman = halaman.await()
                    _uiState.update {
                        it.copy(
                            daftar = hasilHalaman,
                            totalPoin = hasilRingkasan.totalPoin,
                            totalBeratKg = hasilRingkasan.totalBeratKg,
                            jumlahSetoran = hasilRingkasan.jumlahSetoran,
                            adaHalamanBerikutnya = hasilHalaman.size == UKURAN_HALAMAN,
                            sedangMemuat = false
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = e.pesanRamah()) }
            }
        }
    }

    /** Mengambil halaman berikutnya. Dipanggil saat pengguna menggulir ke bawah daftar. */
    fun muatLagi() {
        val state = _uiState.value
        // Jangan memuat dua kali bersamaan, dan berhenti bila halaman sudah habis
        if (state.sedangMemuat || state.sedangMemuatLagi || !state.adaHalamanBerikutnya) return

        _uiState.update { it.copy(sedangMemuatLagi = true, pesanErrorHalaman = null) }
        jobMuatLagi = viewModelScope.launch {
            try {
                val halaman = repository.ambilHalaman(
                    mulai = state.daftar.size.toLong(),
                    jumlah = UKURAN_HALAMAN
                )
                _uiState.update {
                    it.copy(
                        // distinctBy: berjaga-jaga bila ada baris yang terambil dua kali
                        daftar = (it.daftar + halaman).distinctBy { s -> s.id },
                        adaHalamanBerikutnya = halaman.size == UKURAN_HALAMAN,
                        sedangMemuatLagi = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(sedangMemuatLagi = false, pesanErrorHalaman = e.pesanRamah())
                }
            }
        }
    }

    companion object {
        /** Jumlah setoran per halaman. Jauh di bawah batas 1.000 baris Supabase. */
        const val UKURAN_HALAMAN = 20
    }
}
