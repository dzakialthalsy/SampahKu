package com.example.sampahku.feature.setoran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sampahku.ui.theme.SampahKuTheme
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/** total poin dan total berat. */
@Composable
fun KartuRingkasanSetoran(
    totalPoin: Long,
    totalBeratKg: Double,
    jumlahSetoran: Long,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Total poin",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = formatAngka(totalPoin),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Total berat",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = formatBerat(totalBeratKg),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            // PERBAIKAN [P3]: jumlah semua setoran, dihitung database
            Text(
                text = "Dari ${formatAngka(jumlahSetoran)} setoran",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

/** item list. */
@Composable
fun KartuSetoran(
    setoran: Setoran,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = setoran.jenisSampah,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${formatBerat(setoran.beratKg)} • ${formatTanggalSetoran(setoran.createdAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Text(
                text = "+${setoran.poin} poin",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/** tampilan saat gagal memuat. */
@Composable
fun TampilanGagalSetoran(pesan: String, onCobaLagi: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = pesan, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        OutlinedButton(onClick = onCobaLagi, modifier = Modifier.padding(top = 16.dp)) {
            Text("Coba lagi")
        }
    }
}

/**
 * PERBAIKAN [P3]: baris di bawah daftar.
 * - Masih ada halaman: tampil lingkaran memuat dan halaman berikutnya diminta otomatis.
 * - Gagal memuat halaman: tampil pesan dan tombol "Coba lagi" (tidak mengulang otomatis).
 */
@Composable
fun FooterHalamanSetoran(
    jumlahTampil: Int,
    pesanError: String?,
    onMuatLagi: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        if (pesanError != null) {
            Text(
                text = pesanError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            OutlinedButton(onClick = onMuatLagi, modifier = Modifier.padding(top = 8.dp)) {
                Text("Coba lagi")
            }
        } else {
            // Baris ini baru digambar saat pengguna menggulir sampai bawah,
            // jadi permintaan halaman berikutnya terjadi tepat waktu.
            // Kunci jumlahTampil: setiap halaman baru masuk, efek ini boleh jalan lagi.
            LaunchedEffect(jumlahTampil) { onMuatLagi() }
            CircularProgressIndicator(modifier = Modifier.size(28.dp))
        }
    }
}

/** 11000 menjadi "11.000". */
fun formatAngka(angka: Long): String =
    DecimalFormat("#,##0", DecimalFormatSymbols(Locale.forLanguageTag("id-ID"))).format(angka)

fun formatBerat(beratKg: Double): String {
    val format = DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.forLanguageTag("id-ID")))
    return "${format.format(beratKg)} kg"
}

fun formatTanggalSetoran(createdAt: String): String {
    return try {
        val formatMasuk = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val formatKeluar = SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("id-ID"))
        val tanggal = formatMasuk.parse(createdAt.take(19)) ?: return createdAt.take(10)
        formatKeluar.format(tanggal)
    } catch (e: Exception) {
        createdAt.take(10)
    }
}

val contohSetoran = listOf(
    Setoran(
        id = 3, userId = "a", jenisSampah = "Plastik", beratKg = 2.5, poin = 25,
        catatan = "Botol air mineral", createdAt = "2026-12-05T03:15:00+00:00"
    ),
    Setoran(
        id = 2, userId = "a", jenisSampah = "Logam dan kaleng", beratKg = 1.2, poin = 18,
        createdAt = "2026-12-03T08:40:00+00:00"
    ),
    Setoran(
        id = 1, userId = "a", jenisSampah = "Kertas dan kardus", beratKg = 4.0, poin = 20,
        createdAt = "2026-12-01T01:05:00+00:00"
    )
)

@Preview(showBackground = true)
@Composable
fun KartuSetoranPreview() {
    SampahKuTheme {
        KartuSetoran(setoran = contohSetoran.first(), onClick = {}, modifier = Modifier.padding(16.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun KartuRingkasanSetoranPreview() {
    SampahKuTheme {
        KartuRingkasanSetoran(
            totalPoin = 63,
            totalBeratKg = 7.7,
            jumlahSetoran = 3,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FooterHalamanSetoranPreview() {
    SampahKuTheme {
        FooterHalamanSetoran(
            jumlahTampil = 20,
            pesanError = "Tidak bisa terhubung ke server. Periksa koneksi internet.",
            onMuatLagi = {}
        )
    }
}
