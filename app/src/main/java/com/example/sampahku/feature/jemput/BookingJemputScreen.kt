package com.example.sampahku.feature.jemput

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sampahku.core.ui.TopBarKembali
import com.example.sampahku.ui.theme.SampahKuTheme

/** layar versi stateful */
@Composable
fun BookingJemputScreen(
    onKembali: () -> Unit,
    onTersimpan: () -> Unit,
    viewModel: BookingJemputViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    // kalender tetap terbuka bila layar diputar saat sedang memilih
    var tampilkanKalender by rememberSaveable { mutableStateOf(false) }

    // setelah pesan berhasil, kembali ke daftar jemput
    LaunchedEffect(uiState.tersimpan) {
        if (uiState.tersimpan) {
            viewModel.navigasiSelesai()
            onTersimpan()
        }
    }

    Scaffold(topBar = { TopBarKembali(judul = "Pesan Penjemputan", onKembali = onKembali) }) { innerPadding ->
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
    val aktif = !uiState.sedangMenyimpan

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Kotak tanggal: ditekan untuk membuka DatePickerDialog
        OutlinedCard(onClick = onBukaKalender, enabled = aktif, modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(
                        text = "Tanggal penjemputan",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = uiState.tanggalUtc?.let { TanggalJemput.keTampilan(it) } ?: "Belum dipilih",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = if (uiState.tanggalUtc == null) "Pilih" else "Ubah",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
        Text(
            text = "Paling cepat besok, paling lambat 30 hari dari hari ini.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = uiState.alamat,
            onValueChange = onAlamatBerubah,
            label = { Text("Alamat penjemputan") },
            placeholder = { Text("Nama jalan, nomor rumah, RT/RW, patokan") },
            supportingText = {
                Text("${uiState.alamat.trim().length} karakter, minimal ${BookingJemputViewModel.MIN_ALAMAT}")
            },
            minLines = 2,
            maxLines = 4,
            enabled = aktif,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth()
        )

        Text(text = "Jenis sampah", style = MaterialTheme.typography.titleSmall)

        // pilihan jenis sampah (radio button)
        Column(modifier = Modifier.selectableGroup()) {
            daftarJenisSampahJemput.forEach { jenis ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = uiState.jenisSampah == jenis,
                            enabled = aktif,
                            role = Role.RadioButton,
                            onClick = { onPilihJenis(jenis) }
                        )
                        .padding(vertical = 4.dp)
                ) {
                    RadioButton(selected = uiState.jenisSampah == jenis, onClick = null, enabled = aktif)
                    Text(
                        text = jenis,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }
        }

        OutlinedTextField(
            value = uiState.catatan,
            onValueChange = onCatatanBerubah,
            label = { Text("Catatan (opsional)") },
            placeholder = { Text("Contoh: dua karung, taruh di depan pagar") },
            minLines = 2,
            maxLines = 4,
            enabled = aktif,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth()
        )

        // pesan merah bila input salah atau gagal menyimpan
        if (uiState.pesanError != null) {
            Text(
                text = uiState.pesanError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = onPesan,
            enabled = aktif,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .height(48.dp)
        ) {
            if (uiState.sedangMenyimpan) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = LocalContentColor.current
                )
                Spacer(Modifier.width(12.dp))
                Text("Menyimpan...")
            } else {
                Text("Pesan")
            }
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

@Preview(showBackground = true)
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
