package com.example.sampahku.feature.jemput

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sampahku.ui.theme.SampahKuTheme

/** layar versi stateful */
@Composable
fun BookingJemputScreen(
    onKembali: () -> Unit,
    onTersimpan: () -> Unit,
    viewModel: BookingJemputViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val warna = warnaJemput()
    // kalender tetap terbuka bila layar diputar saat sedang memilih
    var tampilkanKalender by rememberSaveable { mutableStateOf(false) }

    // setelah pesan berhasil, kembali ke daftar jemput
    LaunchedEffect(uiState.tersimpan) {
        if (uiState.tersimpan) {
            viewModel.navigasiSelesai()
            onTersimpan()
        }
    }

    Scaffold(
        containerColor = warna.latar,
        topBar = { TopBarJemput(judul = "Pesan Penjemputan", onKembali = onKembali, warna = warna) }
    ) { innerPadding ->
        BookingJemputContent(
            uiState = uiState,
            onBukaKalender = { tampilkanKalender = true },
            onAlamatBerubah = viewModel::ubahAlamat,
            onPilihJenis = viewModel::pilihJenis,
            onCatatanBerubah = viewModel::ubahCatatan,
            onPesan = viewModel::pesan,
            modifier = Modifier.padding(innerPadding)
        )
    }

    if (tampilkanKalender) {
        DialogPilihTanggal(
            tanggalAwal = uiState.tanggalUtc,
            onPilih = viewModel::pilihTanggal,
            onTutup = { tampilkanKalender = false }
        )
    }
}

/** versi stateless yang hanya menampilkan state dan meneruskan event ke ViewModel */
@Composable
fun BookingJemputContent(
    uiState: FormJemputUiState,
    onBukaKalender: () -> Unit,
    onAlamatBerubah: (String) -> Unit,
    onPilihJenis: (String) -> Unit,
    onCatatanBerubah: (String) -> Unit,
    onPesan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val warna = warnaJemput()
    val aktif = !uiState.sedangMenyimpan
    val warnaField = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = warna.aksenIkon,
        unfocusedBorderColor = warna.garis,
        focusedLabelColor = warna.aksenIkon,
        cursorColor = warna.aksenIkon,
        focusedContainerColor = warna.kartu,
        unfocusedContainerColor = warna.kartu,
        disabledContainerColor = warna.kartu
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = LebarKontenJemput)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Isi detail di bawah, petugas akan menjemput sampah sesuai jadwal.",
                style = MaterialTheme.typography.bodyMedium,
                color = warna.teksSekunder
            )

            // 1. Tanggal
            KartuBagianJemput(
                judul = "Tanggal penjemputan",
                keterangan = "Paling cepat besok, paling lambat ${TanggalJemput.BATAS_HARI} hari lagi",
                ikon = Icons.Filled.DateRange,
                warna = warna
            ) {
                PemilihTanggal(
                    tanggalUtc = uiState.tanggalUtc,
                    aktif = aktif,
                    onClick = onBukaKalender,
                    warna = warna
                )
            }

            // 2. Alamat
            KartuBagianJemput(
                judul = "Alamat penjemputan",
                keterangan = "Nama jalan, nomor rumah, RT/RW, patokan",
                ikon = Icons.Filled.LocationOn,
                warna = warna
            ) {
                OutlinedTextField(
                    value = uiState.alamat,
                    onValueChange = onAlamatBerubah,
                    placeholder = { Text("Contoh: Jl. Veteran No. 10, dekat masjid") },
                    supportingText = {
                        Text("${uiState.alamat.trim().length} karakter, minimal ${BookingJemputViewModel.MIN_ALAMAT}")
                    },
                    minLines = 2,
                    maxLines = 4,
                    enabled = aktif,
                    shape = RoundedCornerShape(14.dp),
                    colors = warnaField,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 3. Jenis sampah
            KartuBagianJemput(
                judul = "Jenis sampah",
                keterangan = "Pilih satu jenis yang paling banyak",
                ikon = Icons.Filled.Delete,
                warna = warna
            ) {
                Column(
                    modifier = Modifier.selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    daftarJenisSampahJemput.forEach { jenis ->
                        OpsiJenisSampah(
                            jenis = jenis,
                            terpilih = uiState.jenisSampah == jenis,
                            aktif = aktif,
                            onClick = { onPilihJenis(jenis) },
                            warna = warna
                        )
                    }
                }
            }

            // 4. Catatan
            KartuBagianJemput(
                judul = "Catatan",
                keterangan = "Info tambahan untuk petugas",
                labelKanan = "Opsional",
                ikon = Icons.Filled.Edit,
                warna = warna
            ) {
                OutlinedTextField(
                    value = uiState.catatan,
                    onValueChange = onCatatanBerubah,
                    placeholder = { Text("Contoh: dua karung, taruh di depan pagar") },
                    minLines = 2,
                    maxLines = 4,
                    enabled = aktif,
                    shape = RoundedCornerShape(14.dp),
                    colors = warnaField,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // pesan merah bila input salah atau gagal menyimpan
            if (uiState.pesanError != null) {
                BannerErrorJemput(uiState.pesanError)
            }

            Button(
                onClick = onPesan,
                enabled = aktif,
                shape = BentukTombolJemput,
                colors = ButtonDefaults.buttonColors(
                    containerColor = warna.tombol,
                    contentColor = warna.onTombol,
                    disabledContainerColor = warna.tombol.copy(alpha = 0.6f),
                    disabledContentColor = warna.onTombol
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .heightIn(min = 54.dp)
            ) {
                if (uiState.sedangMenyimpan) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = LocalContentColor.current
                    )
                    Spacer(Modifier.width(12.dp))
                    Text("Menyimpan...", fontWeight = FontWeight.SemiBold)
                } else {
                    Text("Pesan Penjemputan", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/** Baris yang ditekan untuk membuka kalender. */
@Composable
private fun PemilihTanggal(
    tanggalUtc: Long?,
    aktif: Boolean,
    onClick: () -> Unit,
    warna: WarnaJemput
) {
    val terisi = tanggalUtc != null
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (terisi) warna.aksenLatar else warna.latar)
            .border(
                BorderStroke(1.dp, if (terisi) warna.aksenIkon.copy(alpha = 0.35f) else warna.garis),
                RoundedCornerShape(14.dp)
            )
            .clickable(
                enabled = aktif,
                role = Role.Button,
                onClickLabel = "Pilih tanggal penjemputan",
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tanggalUtc?.let { TanggalJemput.keTampilanLengkap(it) } ?: "Belum dipilih",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (terisi) warna.aksenIkon else warna.teksSekunder
            )
        }
        Text(
            text = if (terisi) "Ubah" else "Pilih tanggal",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = warna.aksenIkon
        )
    }
}

/** Satu pilihan jenis sampah: baris membulat dengan radio, menyala saat terpilih. */
@Composable
private fun OpsiJenisSampah(
    jenis: String,
    terpilih: Boolean,
    aktif: Boolean,
    onClick: () -> Unit,
    warna: WarnaJemput
) {
    val bentuk = RoundedCornerShape(14.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(bentuk)
            .background(if (terpilih) warna.aksenLatar else warna.kartu)
            .border(
                BorderStroke(if (terpilih) 1.5.dp else 1.dp, if (terpilih) warna.aksenIkon else warna.garis),
                bentuk
            )
            .selectable(
                selected = terpilih,
                enabled = aktif,
                role = Role.RadioButton,
                onClick = onClick
            )
            .heightIn(min = 48.dp)
            .padding(horizontal = 6.dp)
    ) {
        RadioButton(
            selected = terpilih,
            onClick = null,
            enabled = aktif,
            colors = RadioButtonDefaults.colors(
                selectedColor = warna.aksenIkon,
                unselectedColor = warna.teksSekunder
            ),
            modifier = Modifier.padding(start = 6.dp)
        )
        Text(
            text = jenis,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (terpilih) FontWeight.SemiBold else FontWeight.Normal,
            color = if (terpilih) warna.aksenIkon else warna.teks,
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
        )
        if (terpilih) {
            Icon(
                Icons.Filled.Check,
                contentDescription = null,
                tint = warna.aksenIkon,
                modifier = Modifier
                    .padding(end = 10.dp)
                    .size(18.dp)
            )
        }
    }
}

/**
 * tanggal hari ini dan yang sudah lewat tidak bisa dipilih,
 * dan berlaku pada tanggal lebih dari 30 hari ke depan
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogPilihTanggal(
    tanggalAwal: Long?,
    onPilih: (Long) -> Unit,
    onTutup: () -> Unit
) {
    val hariIni = remember { TanggalJemput.hariIniUtc() }
    val tanggalBoleh = remember(hariIni) {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                TanggalJemput.bolehDipilih(utcTimeMillis, hariIni)
        }
    }
    val state = rememberDatePickerState(
        initialSelectedDateMillis = tanggalAwal,
        initialDisplayedMonthMillis = tanggalAwal ?: (hariIni + TanggalJemput.SATU_HARI),
        selectableDates = tanggalBoleh
    )

    DatePickerDialog(
        onDismissRequest = onTutup,
        confirmButton = {
            TextButton(
                onClick = {
                    state.selectedDateMillis?.let(onPilih)
                    onTutup()
                },
                enabled = state.selectedDateMillis != null
            ) { Text("Pilih") }
        },
        dismissButton = {
            TextButton(onClick = onTutup) { Text("Batal") }
        }
    ) {
        DatePicker(state = state)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F7F0, widthDp = 412, heightDp = 1100)
@Composable
fun BookingJemputContentPreview() {
    SampahKuTheme {
        BookingJemputContent(
            uiState = FormJemputUiState(
                tanggalUtc = 1796688000000L,
                alamat = "Jl. Veteran No. 10, Ketawanggede, Malang",
                jenisSampah = "Plastik"
            ),
            onBukaKalender = {},
            onAlamatBerubah = {},
            onPilihJenis = {},
            onCatatanBerubah = {},
            onPesan = {}
        )
    }
}