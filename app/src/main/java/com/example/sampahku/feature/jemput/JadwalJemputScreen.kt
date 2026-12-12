package com.example.sampahku.feature.jemput

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sampahku.core.ui.LayarMemuat
import com.example.sampahku.ui.theme.SampahKuTheme

/**
 * versi stateful
 *
 * param adaPerubahan bernilai true bila layar booking baru memesan jadwal
 * atau layar detail jemput baru membatalkan jadwal sehingga daftar dimuat ulang
 */
@Composable
fun JadwalJemputScreen(
    adaPerubahan: Boolean,
    onPerubahanDiterima: () -> Unit,
    onKembali: () -> Unit,
    onBooking: () -> Unit,
    onBukaDetail: (Long) -> Unit,
    viewModel: JemputViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val warna = warnaJemput()

    // menerima hasil dari layar booking jemput / layar detail jemput lewat savedStateHandle
    LaunchedEffect(adaPerubahan) {
        if (adaPerubahan) {
            viewModel.muat()
            onPerubahanDiterima()
        }
    }

    Scaffold(
        containerColor = warna.latar,
        topBar = { TopBarJemput(judul = "Jemput Sampah", onKembali = onKembali, warna = warna) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onBooking,
                containerColor = warna.tombol,
                contentColor = warna.onTombol,
                shape = RoundedCornerShape(18.dp),
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Pesan Jemput", fontWeight = FontWeight.SemiBold) }
            )
        }
    ) { innerPadding ->
        JadwalJemputContent(
            uiState = uiState,
            onCobaLagi = viewModel::muat,
            onBooking = onBooking,
            onBukaDetail = onBukaDetail,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

/** versi stateless yang hanya menampilkan state. Dipakai juga oleh Preview. */
@Composable
fun JadwalJemputContent(
    uiState: JemputUiState,
    onCobaLagi: () -> Unit,
    onBooking: () -> Unit,
    onBukaDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val warna = warnaJemput()
    val belumAdaData = uiState.daftar.isEmpty()

    // dibagi dua: yang masih berjalan di atas, yang sudah selesai/dibatalkan di bawah
    val (aktif, riwayat) = remember(uiState.daftar) {
        val (a, r) = uiState.daftar.partition { it.status in tahapanJemput.take(2) }
        a to r.sortedByDescending { it.tanggal }
    }

    when {
        // memuat pertama kali
        uiState.sedangMemuat && belumAdaData -> LayarMemuat(modifier.background(warna.latar))

        // gagal dan belum ada data yang bisa ditampilkan
        uiState.pesanError != null && belumAdaData -> TampilanGagalJemput(
            pesan = uiState.pesanError,
            onCobaLagi = onCobaLagi,
            modifier = modifier
        )

        else -> Column(modifier = modifier.fillMaxSize()) {
            if (uiState.sedangMemuat) {
                LinearProgressIndicator(
                    color = warna.aksenIkon,
                    trackColor = warna.aksenLatar,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .widthIn(max = LebarKontenJemput)
                        .fillMaxSize()
                ) {
                    item(key = "hero") {
                        HeroJemput(jadwalTerdekat = aktif.firstOrNull(), jumlahAktif = aktif.size)
                    }

                    if (uiState.pesanError != null) {
                        item(key = "error") { BannerErrorJemput(uiState.pesanError) }
                    }

                    if (belumAdaData) {
                        item(key = "kosong") {
                            TampilanKosongJemput(onBooking = onBooking, modifier = Modifier.padding(top = 8.dp))
                        }
                    }

                    if (aktif.isNotEmpty()) {
                        item(key = "judul-aktif") {
                            JudulBagianJemput(
                                teks = "Jadwal aktif",
                                jumlah = aktif.size,
                                warna = warna,
                                modifier = Modifier.padding(top = 14.dp)
                            )
                        }
                        items(aktif, key = { it.id }) { jadwal ->
                            KartuJemput(jadwal = jadwal, onClick = { onBukaDetail(jadwal.id) })
                        }
                    }

                    if (riwayat.isNotEmpty()) {
                        item(key = "judul-riwayat") {
                            JudulBagianJemput(
                                teks = "Riwayat",
                                jumlah = riwayat.size,
                                warna = warna,
                                modifier = Modifier.padding(top = 14.dp)
                            )
                        }
                        items(riwayat, key = { it.id }) { jadwal ->
                            KartuJemput(jadwal = jadwal, onClick = { onBukaDetail(jadwal.id) })
                        }
                    }
                }
            }
        }
    }
}

/** Kartu gradasi di atas daftar, senada dengan kartu sapaan di Home. */
@Composable
private fun HeroJemput(jadwalTerdekat: Penjemputan?, jumlahAktif: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 150.dp)
            .clip(BentukHeroJemput)
            .background(Brush.linearGradient(listOf(HijauHutanJemput, HijauHeroJemput)))
            .padding(22.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (jadwalTerdekat != null) "Penjemputan berikutnya" else "Jemput Sampah",
                style = MaterialTheme.typography.titleSmall,
                color = MintHeroJemput
            )
            Text(
                text = jadwalTerdekat?.let { TanggalJemput.dariDatabase(it.tanggal) }
                    ?: "Sampah dijemput ke rumah",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
                color = TeksHeroJemput,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = if (jadwalTerdekat != null) {
                    val mundur = TanggalJemput.hitungMundur(jadwalTerdekat.tanggal)
                    listOfNotNull(mundur, jadwalTerdekat.jenisSampah).joinToString(" • ")
                } else {
                    "Pilih tanggal, isi alamat, dan petugas akan datang."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MintHeroJemput,
                modifier = Modifier.padding(top = 8.dp)
            )
            if (jumlahAktif > 1) {
                Text(
                    text = "$jumlahAktif jadwal aktif",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = HijauHutanJemput,
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .background(MintHeroJemput, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(TeksHeroJemput.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
                .clearAndSetSemantics {},
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.DateRange,
                contentDescription = null,
                tint = MintHeroJemput,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F7F0, widthDp = 412, heightDp = 860)
@Composable
fun JadwalJemputContentPreview() {
    SampahKuTheme {
        JadwalJemputContent(
            uiState = JemputUiState(daftar = contohJemput, sedangMemuat = false),
            onCobaLagi = {},
            onBooking = {},
            onBukaDetail = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F7F0, widthDp = 412, heightDp = 700)
@Composable
fun JadwalJemputKosongPreview() {
    SampahKuTheme {
        JadwalJemputContent(
            uiState = JemputUiState(sedangMemuat = false),
            onCobaLagi = {},
            onBooking = {},
            onBukaDetail = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121D18, widthDp = 360, heightDp = 760)
@Composable
fun JadwalJemputGelapPreview() {
    SampahKuTheme(darkTheme = true) {
        JadwalJemputContent(
            uiState = JemputUiState(daftar = contohJemput, sedangMemuat = false),
            onCobaLagi = {},
            onBooking = {},
            onBukaDetail = {},
            modifier = Modifier.background(JemputGelap.latar)
        )
    }
}