package com.example.sampahku.feature.jemput

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sampahku.ui.theme.SampahKuTheme

/** item list view untuk satu jadwal penjemputan */
@Composable
fun KartuJemput(
    jadwal: Penjemputan,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = TanggalJemput.dariDatabase(jadwal.tanggal),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                ChipStatusJemput(status = jadwal.status)
            }
            Text(
                text = jadwal.jenisSampah,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 6.dp)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = jadwal.alamat,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** chip warna untuk status: Menunggu, Dijadwalkan, Selesai, Dibatalkan. */
@Composable
fun ChipStatusJemput(status: String, modifier: Modifier = Modifier) {
    val warna = when (status) {
        "Menunggu" -> MaterialTheme.colorScheme.tertiaryContainer
        "Dijadwalkan" -> MaterialTheme.colorScheme.secondaryContainer
        "Selesai" -> MaterialTheme.colorScheme.primaryContainer
        "Dibatalkan" -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    Surface(color = warna, shape = RoundedCornerShape(50), modifier = modifier) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/** tampilan gagal memuat berisi pesan dan tombol "Coba lagi" */
@Composable
fun TampilanGagalJemput(pesan: String, onCobaLagi: () -> Unit, modifier: Modifier = Modifier) {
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

/** Penjelasan singkat tiap status, dipakai di layar detail jemput */
fun keteranganStatusJemput(status: String): String = when (status) {
    "Menunggu" -> "Pesanan sudah diterima dan menunggu dijadwalkan petugas."
    "Dijadwalkan" -> "Petugas sudah menjadwalkan penjemputan. Siapkan sampahmu di tanggal tersebut."
    "Selesai" -> "Sampah sudah dijemput. Terima kasih sudah memilah sampah."
    "Dibatalkan" -> "Penjemputan ini sudah dibatalkan."
    else -> "Status penjemputan: $status"
}

/** Data contoh preview */
val contohJemput = listOf(
    Penjemputan(
        id = 1, userId = "a", tanggal = "2026-12-08",
        alamat = "Jl. Veteran No. 10, Ketawanggede, Lowokwaru, Malang",
        jenisSampah = "Plastik", catatan = "Dua karung di depan pagar",
        status = "Menunggu", createdAt = "2026-12-06T05:00:00+00:00"
    ),
    Penjemputan(
        id = 2, userId = "a", tanggal = "2026-12-12",
        alamat = "Jl. Kertoraharjo No. 5, Malang",
        jenisSampah = "Kertas dan kardus",
        status = "Dijadwalkan", createdAt = "2026-12-05T02:00:00+00:00"
    ),
    Penjemputan(
        id = 3, userId = "a", tanggal = "2026-12-20",
        alamat = "Jl. Sumbersari Gg. 3 No. 21, Malang",
        jenisSampah = "Elektronik",
        status = "Dibatalkan", createdAt = "2026-12-04T09:00:00+00:00"
    )
)

@Preview(showBackground = true)
@Composable
fun KartuJemputPreview() {
    SampahKuTheme {
        KartuJemput(jadwal = contohJemput.first(), onClick = {}, modifier = Modifier.padding(16.dp))
    }
}
