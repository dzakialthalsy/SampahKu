package com.example.sampahku.feature.laporan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.sampahku.ui.theme.SampahKuTheme
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@Composable
fun KartuLaporan(
    laporan: Laporan,
    milikSaya: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp)) {
            FotoLaporan(
                url = laporan.fotoUrl,
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = laporan.judul,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                InfoBaris(
                    ikon = Icons.Filled.LocationOn,
                    teks = laporan.lokasi,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ChipStatus(status = laporan.status)
                    if (milikSaya) {
                        Text(
                            text = "Laporan kamu",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = formatTanggal(laporan.createdAt, denganJam = false),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun FotoLaporan(url: String?, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = "Foto laporan",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ChipStatus(status: String, modifier: Modifier = Modifier) {
    val warna = when (status) {
        "Selesai" -> MaterialTheme.colorScheme.primaryContainer
        "Diproses" -> MaterialTheme.colorScheme.secondaryContainer
        "Baru" -> MaterialTheme.colorScheme.tertiaryContainer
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

@Composable
fun InfoBaris(
    ikon: ImageVector,
    teks: String,
    modifier: Modifier = Modifier,
    maxLines: Int = 1
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = ikon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = teks,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PesanGagal(pesan: String, onCobaLagi: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        OutlinedButton(onClick = onCobaLagi, modifier = Modifier.padding(top = 16.dp)) {
            Text("Coba lagi")
        }
    }
}

fun formatTanggal(createdAt: String, denganJam: Boolean = true): String {
    return try {
        val formatMasuk = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val pola = if (denganJam) "d MMM yyyy, HH.mm" else "d MMM yyyy"
        val formatKeluar = SimpleDateFormat(pola, Locale.forLanguageTag("id-ID"))
        val tanggal = formatMasuk.parse(createdAt.take(19)) ?: return createdAt.take(10)
        formatKeluar.format(tanggal)
    } catch (e: Exception) {
        createdAt.take(10)
    }
}

val contohLaporan = listOf(
    Laporan(
        id = 1,
        userId = "a",
        judul = "Tumpukan plastik di pinggir sungai",
        lokasi = "Jl. Sukarno Hatta, dekat jembatan",
        deskripsi = "Sudah menumpuk sekitar seminggu dan mulai bau.",
        status = "Baru",
        createdAt = "2026-12-02T03:15:00+00:00"
    ),
    Laporan(
        id = 2,
        userId = "b",
        judul = "Sampah rumah tangga di lahan kosong",
        lokasi = "Perumahan Griya Asri blok C",
        status = "Diproses",
        createdAt = "2026-11-30T08:40:00+00:00"
    ),
    Laporan(
        id = 3,
        userId = "a",
        judul = "Kardus bekas di depan pasar",
        lokasi = "Pasar Dinoyo, pintu timur",
        status = "Selesai",
        createdAt = "2026-11-27T01:05:00+00:00"
    )
)

@Preview(showBackground = true)
@Composable
fun KartuLaporanPreview() {
    SampahKuTheme {
        KartuLaporan(
            laporan = contohLaporan.first(),
            milikSaya = true,
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
