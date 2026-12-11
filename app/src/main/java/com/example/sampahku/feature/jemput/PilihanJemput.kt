package com.example.sampahku.feature.jemput

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Nama Teks sama dengan yang dipakai fitur setor sampah
 */
val daftarJenisSampahJemput = listOf(
    "Plastik",
    "Kertas dan kardus",
    "Logam dan kaleng",
    "Kaca",
    "Elektronik"
)

/**
 * Bantuan tanggal untuk fitur Jemput Sampah
 * DatePicker Material3 memberi tanggal sebagai milidetik UTC jam 00.00,
 * semua perhitungan di sini memakai zona UTC supaya tanggal tidak bergeser.
 * Sengaja tidak memakai java.time karena minSdk aplikasi 24
 */
object TanggalJemput {
    const val SATU_HARI = 24L * 60 * 60 * 1000
    const val BATAS_HARI = 30

    private val UTC: TimeZone = TimeZone.getTimeZone("UTC")

    /** Tanggal hari ini menurut HP sebagai milidetik UTC jam 00.00 */
    fun hariIniUtc(): Long {
        val lokal = Calendar.getInstance()
        return Calendar.getInstance(UTC).apply {
            clear()
            set(
                lokal.get(Calendar.YEAR),
                lokal.get(Calendar.MONTH),
                lokal.get(Calendar.DAY_OF_MONTH)
            )
        }.timeInMillis
    }

    /** Aturan paling cepat besok, paling lambat 30 hari dari hari ini */
    fun bolehDipilih(tanggalUtc: Long, hariIni: Long = hariIniUtc()): Boolean =
        tanggalUtc in (hariIni + SATU_HARI)..(hariIni + BATAS_HARI * SATU_HARI)

    /** Milidetik dari DatePicker menjadi "2026-12-08" untuk dikirim ke database */
    fun keFormatDatabase(tanggalUtc: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = UTC }
            .format(Date(tanggalUtc))

    /** Milidetik dari DatePicker menjadi "8 Des 2026" untuk ditampilkan */
    fun keTampilan(tanggalUtc: Long): String =
        SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("id-ID")).apply { timeZone = UTC }
            .format(Date(tanggalUtc))

    /** "2026-12-08" dari database menjadi "8 Des 2026" */
    fun dariDatabase(tanggal: String): String {
        return try {
            val masuk = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = UTC }
            val hasil = masuk.parse(tanggal.take(10)) ?: return tanggal
            keTampilan(hasil.time)
        } catch (e: Exception) {
            tanggal
        }
    }
}
