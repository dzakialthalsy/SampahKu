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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sampahku.core.ui.LayarMemuat
import com.example.sampahku.ui.theme.SampahKuTheme

/** idJadwal dikirim dari jadwal jemput lewat route. */
@Composable
fun DetailJemputScreen(
    idJadwal: Long,
    onKembali: () -> Unit,
    onDibatalkan: () -> Unit,
    viewModel: DetailJemputViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val warna = warnaJemput()
    var tampilkanDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(idJadwal) { viewModel.muat(idJadwal) }

    // setelah berhasil dibatalkan, beri tahu layar jadwal jemput supaya memuat ulang
    LaunchedEffect(uiState.baruDibatalkan) {
        if (uiState.baruDibatalkan) {
            viewModel.pemberitahuanTerkirim()
            onDibatalkan()
        }
    }

    Scaffold(
        containerColor = warna.latar,
        topBar = { TopBarJemput(judul = "Detail Penjemputan", onKembali = onKembali, warna = warna) }
    ) { innerPadding ->
        val jadwal = uiState.jadwal
        when {
            uiState.sedangMemuat -> LayarMemuat(Modifier.padding(innerPadding))
            jadwal == null -> TampilanGagalJemput(
                pesan = uiState.pesanError ?: "Jadwal tidak ditemukan.",
                onCobaLagi = { viewModel.muat(idJadwal, ulangi = true) },
                modifier = Modifier.padding(innerPadding)
            )
            else -> DetailJemputContent(
                jadwal = jadwal,
                bisaDibatalkan = jadwal.status == JemputRepository.STATUS_MENUNGGU,
                sedangMembatalkan = uiState.sedangMembatalkan,
                pesanError = uiState.pesanError,
                onBatalkan = { tampilkanDialog = true },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    if (tampilkanDialog) {
        AlertDialog(
            onDismissRequest = { tampilkanDialog = false },
            icon = { Icon(Icons.Filled.Close, contentDescription = null) },
            title = { Text("Batalkan penjemputan?") },
            text = { Text("Status jadwal akan berubah menjadi Dibatalkan dan tidak bisa dikembalikan.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        tampilkanDialog = false
                        viewModel.batalkan()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Ya, batalkan") }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanDialog = false }) { Text("Tidak") }
            }
        )
    }
}

@Composable
fun DetailJemputContent(
    jadwal: Penjemputan,
    bisaDibatalkan: Boolean,
    sedangMembatalkan: Boolean,
    pesanError: String?,
    onBatalkan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val warna = warnaJemput()

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = LebarKontenJemput)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HeroDetailJemput(jadwal)

            // progres status
            KartuBagianJemput(
                judul = "Status penjemputan",
                ikon = Icons.Filled.Info,
                warna = warna
            ) {
                if (jadwal.status == "Dibatalkan") {
                    StatusDibatalkan(warna)
                } else {
                    TahapanJemput(status = jadwal.status, warna = warna)
                }
                Text(
                    text = keteranganStatusJemput(jadwal.status),
                    style = MaterialTheme.typography.bodyMedium,
                    color = warna.teksSekunder,
                    modifier = Modifier.padding(top = 14.dp)
                )
            }

            // rincian pesanan
            KartuBagianJemput(
                judul = "Rincian pesanan",
                ikon = Icons.Filled.DateRange,
                warna = warna,
                labelKanan = "#${jadwal.id}"
            ) {
                BarisInfoJemput(Icons.Filled.Delete, "Jenis sampah", jadwal.jenisSampah, warna)
                PemisahInfo(warna)
                BarisInfoJemput(Icons.Filled.LocationOn, "Alamat", jadwal.alamat, warna)
                PemisahInfo(warna)
                BarisInfoJemput(Icons.Filled.Edit, "Catatan", jadwal.catatan ?: "Tidak ada catatan", warna)
                PemisahInfo(warna)
                BarisInfoJemput(
                    Icons.Filled.DateRange, "Dipesan pada",
                    TanggalJemput.waktuDibuat(jadwal.createdAt), warna
                )
            }

            if (pesanError != null) {
                BannerErrorJemput(pesanError)
            }

            // tombol Batalkan hanya muncul bila status masih Menunggu
            if (bisaDibatalkan) {
                OutlinedButton(
                    onClick = onBatalkan,
                    enabled = !sedangMembatalkan,
                    shape = BentukTombolJemput,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = warna.kartu,
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (sedangMembatalkan) "Membatalkan..." else "Batalkan penjemputan",
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "Pembatalan hanya bisa dilakukan selama status masih Menunggu.",
                    style = MaterialTheme.typography.bodySmall,
                    color = warna.teksSekunder,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/** Kartu gradasi berisi tanggal penjemputan, senada dengan hero di Home. */
@Composable
private fun HeroDetailJemput(jadwal: Penjemputan) {
    val aktif = jadwal.status in tahapanJemput.take(2)
    val mundur = if (aktif) TanggalJemput.hitungMundur(jadwal.tanggal) else null
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(BentukHeroJemput)
            .background(Brush.linearGradient(listOf(HijauHutanJemput, HijauHeroJemput)))
            .padding(22.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Jadwal penjemputan",
                style = MaterialTheme.typography.titleSmall,
                color = MintHeroJemput,
                modifier = Modifier.weight(1f)
            )
            ChipStatusJemput(status = jadwal.status)
        }
        Text(
            text = TanggalJemput.dariDatabaseLengkap(jadwal.tanggal),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            color = TeksHeroJemput,
            modifier = Modifier.padding(top = 10.dp)
        )
        Text(
            text = listOfNotNull(mundur, jadwal.jenisSampah).joinToString(" • "),
            style = MaterialTheme.typography.bodyMedium,
            color = MintHeroJemput,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

/** Indikator tiga tahap: Menunggu → Dijadwalkan → Selesai. */
@Composable
private fun TahapanJemput(status: String, warna: WarnaJemput) {
    val indeks = tahapanJemput.indexOf(status).coerceAtLeast(0)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "Tahap ${indeks + 1} dari ${tahapanJemput.size}: $status"
            }
    ) {
        tahapanJemput.forEachIndexed { i, nama ->
            val sudah = i <= indeks
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clearAndSetSemantics {},
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GarisTahap(tampil = i > 0, menyala = i <= indeks, warna = warna, modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(if (sudah) warna.aksenIkon else warna.garis, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (i < indeks || (sudah && status == "Selesai")) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = warna.kartu,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = "${i + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (sudah) warna.kartu else warna.teksSekunder
                            )
                        }
                    }
                    GarisTahap(
                        tampil = i < tahapanJemput.lastIndex,
                        menyala = i < indeks,
                        warna = warna,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = nama,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (i == indeks) FontWeight.Bold else FontWeight.Normal,
                    color = if (sudah) warna.teks else warna.teksSekunder,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun GarisTahap(tampil: Boolean, menyala: Boolean, warna: WarnaJemput, modifier: Modifier) {
    Box(
        modifier = modifier
            .height(3.dp)
            .background(
                when {
                    !tampil -> androidx.compose.ui.graphics.Color.Transparent
                    menyala -> warna.aksenIkon
                    else -> warna.garis
                },
                RoundedCornerShape(50)
            )
    )
}

@Composable
private fun StatusDibatalkan(warna: WarnaJemput) {
    val merah = warnaStatusJemput("Dibatalkan", warna.gelap)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(merah.latar, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(merah.teks, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Close, contentDescription = null, tint = merah.latar, modifier = Modifier.size(16.dp))
        }
        Text(
            text = "Penjemputan dibatalkan",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = merah.teks,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}

@Composable
private fun BarisInfoJemput(ikon: ImageVector, label: String, nilai: String, warna: WarnaJemput) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            ikon,
            contentDescription = null,
            tint = warna.teksSekunder,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = warna.teksSekunder
            )
            Text(
                text = nilai,
                style = MaterialTheme.typography.bodyLarge,
                color = warna.teks,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
private fun PemisahInfo(warna: WarnaJemput) {
    HorizontalDivider(
        color = warna.garis,
        modifier = Modifier.padding(start = 30.dp, top = 6.dp, bottom = 6.dp)
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F7F0, widthDp = 412, heightDp = 900)
@Composable
fun DetailJemputContentPreview() {
    SampahKuTheme {
        DetailJemputContent(
            jadwal = contohJemput.first(),
            bisaDibatalkan = true,
            sedangMembatalkan = false,
            pesanError = null,
            onBatalkan = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F7F0, widthDp = 412, heightDp = 800)
@Composable
fun DetailJemputDibatalkanPreview() {
    SampahKuTheme {
        DetailJemputContent(
            jadwal = contohJemput[2],
            bisaDibatalkan = false,
            sedangMembatalkan = false,
            pesanError = null,
            onBatalkan = {}
        )
    }
}