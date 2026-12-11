package com.example.sampahku.feature.setoran

/**
 * Daftar jenis sampah dan poin per kg (PRD bagian 3.5).
 * Angka poin adalah ketentuan tim, bukan harga resmi bank sampah.
 * [label] adalah teks yang disimpan di kolom `jenis_sampah` dan dipakai juga oleh Fitur 3.
 */
enum class JenisSampah(val label: String, val poinPerKg: Int) {
    PLASTIK("Plastik", 10),
    KERTAS("Kertas dan kardus", 5),
    LOGAM("Logam dan kaleng", 15),
    KACA("Kaca", 5),
    ELEKTRONIK("Elektronik", 20);

    companion object {
        /** Mencari jenis sampah dari teks yang tersimpan di database. */
        fun dariLabel(label: String): JenisSampah? = entries.find { it.label == label }
    }
}
