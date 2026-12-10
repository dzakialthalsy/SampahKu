package com.example.sampahku.feature.setoran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sampahku.core.data.pesanRamah
import java.math.BigDecimal
import java.math.RoundingMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** state layar b (form setor). */
data class FormSetoranUiState(
    val jenis: JenisSampah? = null,
    val beratTeks: String = "",
    val catatan: String = "",
    val perkiraanPoin: Int = 0,
    val sedangMenyimpan: Boolean = false,
    val pesanError: String? = null,
    val tersimpan: Boolean = false
)

class TambahSetoranViewModel(
    private val repository: SetoranRepository = SetoranRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormSetoranUiState())
    val uiState: StateFlow<FormSetoranUiState> = _uiState.asStateFlow()

    fun pilihJenis(jenis: JenisSampah) {
        _uiState.update {
            it.copy(
                jenis = jenis,
                perkiraanPoin = hitungPoin(it.beratTeks, jenis) ?: 0,
                pesanError = null
            )
        }
    }

    fun ubahBerat(teks: String) {
        val bersih = teks.trim().take(6)
        _uiState.update {
            it.copy(
                beratTeks = bersih,
                perkiraanPoin = hitungPoin(bersih, it.jenis) ?: 0,
                pesanError = null
            )
        }
    }

    fun ubahCatatan(teks: String) {
        _uiState.update { it.copy(catatan = teks.take(BATAS_CATATAN), pesanError = null) }
    }

    fun simpan() {
        val state = _uiState.value

        // PERBAIKAN [P2]: tombol Simpan bisa ditekan dua kali sebelum layar sempat
        // menggambar ulang tombol menjadi nonaktif. Klik kedua ditolak di sini,
        // jadi insert ke Supabase hanya terjadi satu kali.
        if (state.sedangMenyimpan) return

        val jenis = state.jenis
        val berat = bacaBerat(state.beratTeks)

        // validasi sebelum dikirim ke supabase.
        val pesanValidasi = when {
            jenis == null -> "Pilih jenis sampah dulu."
            state.beratTeks.isBlank() -> "Berat wajib diisi."
            berat == null -> "Berat harus berupa angka, contoh 2,5 (paling banyak 2 angka di belakang koma)."
            berat <= BigDecimal.ZERO -> "Berat harus lebih dari 0 kg."
            berat > BERAT_MAKS -> "Berat paling besar 100 kg."
            else -> null
        }
        if (pesanValidasi != null || jenis == null || berat == null) {
            _uiState.update { it.copy(pesanError = pesanValidasi) }
            return
        }

        val setoranBaru = SetoranBaru(
            jenisSampah = jenis.label,
            beratKg = berat.toDouble(),
            poin = hitungPoin(berat, jenis),
            catatan = state.catatan.trim().ifBlank { null }
        )

        // PERBAIKAN [P2]: tandai "sedang menyimpan" SEBELUM coroutine dijalankan,
        // supaya klik berikutnya langsung tertahan oleh pengecekan di atas.
        _uiState.update { it.copy(sedangMenyimpan = true, pesanError = null) }

        viewModelScope.launch {
            try {
                repository.tambah(setoranBaru)
                // sedangMenyimpan sengaja dibiarkan true: tombol tetap nonaktif
                // sampai layar ini ditutup, jadi tidak bisa menyimpan lagi.
                _uiState.update { it.copy(tersimpan = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMenyimpan = false, pesanError = e.pesanRamah()) }
            }
        }
    }

    fun navigasiSelesai() {
        _uiState.update { it.copy(tersimpan = false) }
    }

    companion object {
        const val BATAS_CATATAN = 200
        private val BERAT_MAKS = BigDecimal("100")
        private val POLA_BERAT = Regex("""^\d{1,3}([.,]\d{1,2})?$""")

        /** "2,5" atau "2.5" menjadi 2.5. Hasil null bila bukan angka yang benar. */
        fun bacaBerat(teks: String): BigDecimal? {
            val rapi = teks.trim()
            if (!POLA_BERAT.matches(rapi)) return null
            return rapi.replace(',', '.').toBigDecimalOrNull()
        }

        /** poin = berat x poin per kg. */
        fun hitungPoin(berat: BigDecimal, jenis: JenisSampah): Int =
            berat.multiply(BigDecimal(jenis.poinPerKg))
                .setScale(0, RoundingMode.DOWN)
                .toInt()

        /** perkiraan poin saat mengetik. */
        fun hitungPoin(beratTeks: String, jenis: JenisSampah?): Int? {
            val berat = bacaBerat(beratTeks) ?: return null
            if (jenis == null || berat <= BigDecimal.ZERO || berat > BERAT_MAKS) return null
            return hitungPoin(berat, jenis)
        }
    }
}
