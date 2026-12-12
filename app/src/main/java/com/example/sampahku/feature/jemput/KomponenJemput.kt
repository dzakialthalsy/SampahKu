package com.example.sampahku.feature.jemput

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sampahku.ui.theme.SampahKuTheme

/**
 * Item list untuk satu jadwal penjemputan
 */
@Composable
fun KartuJemput(
    jadwal: Penjemputan,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val warna = warnaJemput()
    val (tgl, bln) = TanggalJemput.tanggalDanBulan(jadwal.tanggal)
    val aktif = jadwal.status == "Menunggu" || jadwal.status == "Dijadwalkan"
    val hitungMundur = if (aktif) TanggalJemput.hitungMundur(jadwal.tanggal) else null

    OutlinedCard(
        onClick = onClick,
        shape = BentukKartuJemput,
        border = BorderStroke(1.dp, warna.garis),
        colors = CardDefaults.outlinedCardColors(containerColor = warna.kartu, contentColor = warna.teks),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // kotak tanggal
            Column(
                modifier = Modifier
                    .size(width = 56.dp, height = 62.dp)
                    .background(
                        if (aktif) warna.aksenLatar else warna.garis.copy(alpha = 0.45f),
                        RoundedCornerShape(14.dp)
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = tgl,
                    fontSize = 22.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (aktif) warna.aksenIkon else warna.teksSekunder
                )
                Text(
                    text = bln,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = if (aktif) warna.aksenIkon else warna.teksSekunder
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = jadwal.jenisSampah,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = warna.teks,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = warna.teksSekunder,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = jadwal.alamat,
                        style = MaterialTheme.typography.bodySmall,
                        color = warna.teksSekunder,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    ChipStatusJemput(status = jadwal.status)
                    if (hitungMundur != null) {
                        Text(
                            text = hitungMundur,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = warna.aksenIkon
                        )
                    }
                }
            }

            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = warna.teksSekunder,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

/** label status berbentuk pil dengan warna: Menunggu, Dijadwalkan, Selesai, Dibatalkan. */
@Composable
fun ChipStatusJemput(status: String, modifier: Modifier = Modifier) {
    val warna = warnaStatusJemput(status, warnaJemput().gelap)
    Row(
        modifier = modifier
            .background(warna.latar, CircleShape)
            .padding(start = 8.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(6.dp)
                .background(warna.teks, CircleShape)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = warna.teks
        )
    }
}

/** Banner pesan error di dalam halaman */
@Composable
internal fun BannerErrorJemput(pesan: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Filled.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(start = 10.dp)
        )
    }
}

/** tampilan saat daftar jadwal masih kosong. */
@Composable
internal fun TampilanKosongJemput(onBooking: () -> Unit, modifier: Modifier = Modifier) {
    val warna = warnaJemput()
    OutlinedCard(
        shape = BentukKartuJemput,
        border = BorderStroke(1.dp, warna.garis),
        colors = CardDefaults.outlinedCardColors(containerColor = warna.kartu, contentColor = warna.teks),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TileIkonJemput(Icons.Filled.DateRange, warna.aksenLatar, warna.aksenIkon, ukuran = 56.dp)
            Text(
                text = "Belum ada jadwal",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = warna.teks,
                modifier = Modifier.padding(top = 14.dp)
            )
            Text(
                text = "Pesan penjemputan dan petugas akan datang mengambil sampah terpilahmu.",
                style = MaterialTheme.typography.bodyMedium,
                color = warna.teksSekunder,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .widthIn(max = 300.dp)
                    .padding(top = 6.dp)
            )
            Button(
                onClick = onBooking,
                shape = BentukTombolJemput,
                colors = ButtonDefaults.buttonColors(
                    containerColor = warna.tombol,
                    contentColor = warna.onTombol
                ),
                modifier = Modifier
                    .padding(top = 18.dp)
                    .heightIn(min = 48.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Pesan sekarang", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/** tampilan gagal memuat berisi pesan dan tombol "Coba lagi" */
@Composable
fun TampilanGagalJemput(pesan: String, onCobaLagi: () -> Unit, modifier: Modifier = Modifier) {
    val warna = warnaJemput()
    val status = warnaStatusJemput("Dibatalkan", warna.gelap)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(warna.latar)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TileIkonJemput(
            Icons.Filled.Warning, status.latar, status.teks, ukuran = 56.dp,
            modifier = Modifier.clearAndSetSemantics {}
        )
        Text(
            text = "Gagal memuat",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = warna.teks,
            modifier = Modifier.padding(top = 14.dp)
        )
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodyMedium,
            color = warna.teksSekunder,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .widthIn(max = 320.dp)
                .padding(top = 6.dp)
        )
        OutlinedButton(
            onClick = onCobaLagi,
            shape = BentukTombolJemput,
            border = BorderStroke(1.dp, warna.garis),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = warna.kartu,
                contentColor = warna.teks
            ),
            modifier = Modifier
                .padding(top = 18.dp)
                .heightIn(min = 48.dp)
        ) {
            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Coba lagi")
        }
    }
}

/** urutan tahapan untuk indikator progres di layar detail */
internal val tahapanJemput = listOf("Menunggu", "Dijadwalkan", "Selesai")

/** penjelasan singkat tiap status, dipakai di layar detail jemput */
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
    ),
    Penjemputan(
        id = 4, userId = "a", tanggal = "2026-11-28",
        alamat = "Jl. Veteran No. 10, Ketawanggede, Lowokwaru, Malang",
        jenisSampah = "Logam dan kaleng",
        status = "Selesai", createdAt = "2026-11-25T09:00:00+00:00"
    )
)

@Preview(showBackground = true, backgroundColor = 0xFFF5F7F0)
@Composable
fun KartuJemputPreview() {
    SampahKuTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            contohJemput.forEach { KartuJemput(jadwal = it, onClick = {}) }
            Spacer(Modifier.height(4.dp))
        }
    }
}