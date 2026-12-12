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

    private val ID: Locale = Locale.forLanguageTag("id-ID")

    private fun keMilidetik(tanggal: String): Long? = try {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = UTC }
            .parse(tanggal.take(10))?.time
    } catch (e: Exception) {
        null
    }

    /** "2026-12-08" menjadi Pair("8", "DES") untuk kotak tanggal di kartu */
    fun tanggalDanBulan(tanggal: String): Pair<String, String> {
        val ms = keMilidetik(tanggal) ?: return tanggal.takeLast(2) to ""
        val hari = SimpleDateFormat("d", ID).apply { timeZone = UTC }.format(Date(ms))
        val bulan = SimpleDateFormat("MMM", ID).apply { timeZone = UTC }.format(Date(ms))
        return hari to bulan.uppercase(ID)
    }

    /** Milidetik dari DatePicker menjadi "Selasa, 8 Des 2026" */
    fun keTampilanLengkap(tanggalUtc: Long): String =
        SimpleDateFormat("EEEE, d MMM yyyy", ID).apply { timeZone = UTC }.format(Date(tanggalUtc))

    /** "2026-12-08" dari database menjadi "Selasa, 8 Des 2026" */
    fun dariDatabaseLengkap(tanggal: String): String =
        keMilidetik(tanggal)?.let { keTampilanLengkap(it) } ?: tanggal

    /** selisih hari dari hari ini, contoh 1 untuk besok. Null bila format salah. */
    fun selisihHari(tanggal: String, hariIni: Long = hariIniUtc()): Long? =
        keMilidetik(tanggal)?.let { (it - hariIni) / SATU_HARI }

    /** "Besok", "3 hari lagi", "Hari ini", atau null bila sudah lewat */
    fun hitungMundur(tanggal: String): String? = when (val n = selisihHari(tanggal)) {
        null -> null
        0L -> "Hari ini"
        1L -> "Besok"
        in 2L..Long.MAX_VALUE -> "$n hari lagi"
        else -> null
    }

    /** created_at dari supabase (UTC) menjadi "6 Des 2026, 12:00" di zona waktu HP */
    fun waktuDibuat(createdAt: String): String = try {
        val masuk = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply { timeZone = UTC }
        val hasil = masuk.parse(createdAt.take(19)) ?: throw IllegalArgumentException()
        SimpleDateFormat("d MMM yyyy, HH:mm", ID).format(hasil)
    } catch (e: Exception) {
        createdAt.take(10)
    }
}