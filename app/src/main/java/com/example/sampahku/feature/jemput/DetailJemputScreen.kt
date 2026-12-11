package com.example.sampahku.feature.jemput


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sampahku.core.ui.LayarMemuat
import com.example.sampahku.core.ui.TopBarKembali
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
        topBar = { TopBarKembali(judul = "Detail Penjemputan", onKembali = onKembali) }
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
            title = { Text("Batalkan penjemputan?") },
            text = { Text("Status jadwal akan berubah menjadi Dibatalkan.") },
            confirmButton = {
                TextButton(onClick = {
                    tampilkanDialog = false
                    viewModel.batalkan()
                }) { Text("Ya, batalkan") }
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
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ChipStatusJemput(status = jadwal.status)
        Text(
            text = TanggalJemput.dariDatabase(jadwal.tanggal),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        HorizontalDivider()
        BarisInfoJemput(label = "Jenis sampah", nilai = jadwal.jenisSampah)
        BarisInfoJemput(label = "Alamat", nilai = jadwal.alamat)
        BarisInfoJemput(label = "Catatan", nilai = jadwal.catatan ?: "-")
        HorizontalDivider()

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = keteranganStatusJemput(jadwal.status),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp)
            )
        }

        if (pesanError != null) {
            Text(text = pesanError, color = MaterialTheme.colorScheme.error)
        }

        // tombol Batalkan hanya muncul bila status masih Menunggu
        if (bisaDibatalkan) {
            OutlinedButton(
                onClick = onBatalkan,
                enabled = !sedangMembatalkan,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (sedangMembatalkan) "Membatalkan..." else "Batalkan penjemputan")
            }
        }
    }
}

@Composable
private fun BarisInfoJemput(label: String, nilai: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(2f)
        )
    }
}

@Preview(showBackground = true)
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
