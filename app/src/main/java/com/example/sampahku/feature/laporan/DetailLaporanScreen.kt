package com.example.sampahku.feature.laporan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sampahku.core.ui.LayarMemuat
import com.example.sampahku.ui.theme.SampahKuTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailLaporanScreen(
    idLaporan: Long,
    onKembali: () -> Unit,
    onDihapus: () -> Unit,
    viewModel: DetailLaporanViewModel = viewModel()
) {
    val detailState by viewModel.detailState.collectAsState()
    val sedangMenghapus by viewModel.sedangMenghapus.collectAsState()
    val terhapus by viewModel.terhapus.collectAsState()
    val pesanError by viewModel.pesanError.collectAsState()
    var tampilkanDialog by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(idLaporan) {
        viewModel.muatLaporan(idLaporan)
    }

    LaunchedEffect(terhapus) {
        if (terhapus) onDihapus()
    }

    LaunchedEffect(pesanError) {
        pesanError?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanErrorSudahTampil()
        }
    }

    val laporan = (detailState as? UiState.Success)?.data
    val bisaDihapus = laporan != null && viewModel.milikSaya(laporan)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Laporan") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    if (bisaDihapus) {
                        IconButton(
                            onClick = { tampilkanDialog = true },
                            enabled = !sedangMenghapus
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Hapus laporan")
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        when (val state = detailState) {
            is UiState.Loading -> LayarMemuat(Modifier.padding(innerPadding))
            is UiState.Error -> PesanGagal(
                pesan = state.message,
                onCobaLagi = { viewModel.muatLaporan(idLaporan, ulangi = true) },
                modifier = Modifier.padding(innerPadding)
            )
            is UiState.Success -> DetailLaporanContent(
                laporan = state.data,
                sedangMenghapus = sedangMenghapus,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    if (tampilkanDialog) {
        AlertDialog(
            onDismissRequest = { tampilkanDialog = false },
            title = { Text("Hapus laporan?") },
            text = { Text("Laporan beserta fotonya akan dihapus dan tidak bisa dikembalikan.") },
            confirmButton = {
                TextButton(onClick = {
                    tampilkanDialog = false
                    viewModel.hapusLaporan()
                }) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun DetailLaporanContent(
    laporan: Laporan,
    sedangMenghapus: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        if (sedangMenghapus) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        FotoLaporan(
            url = laporan.fotoUrl,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
        )

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChipStatus(status = laporan.status)
            Text(
                text = laporan.judul,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
            InfoBaris(ikon = Icons.Filled.LocationOn, teks = laporan.lokasi, maxLines = 3)
            InfoBaris(ikon = Icons.Filled.DateRange, teks = formatTanggal(laporan.createdAt))

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text(text = "Keterangan", style = MaterialTheme.typography.titleSmall)
            Text(
                text = laporan.deskripsi ?: "Tidak ada keterangan tambahan.",
                style = MaterialTheme.typography.bodyLarge,
                color = if (laporan.deskripsi == null) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text(
                    text = keteranganStatus(laporan.status),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

fun keteranganStatus(status: String): String = when (status) {
    "Baru" -> "Laporan sudah diterima dan menunggu dicek petugas bank sampah."
    "Diproses" -> "Petugas sedang menindaklanjuti laporan ini."
    "Selesai" -> "Sampah di lokasi ini sudah dibersihkan. Terima kasih sudah melapor."
    else -> "Status laporan: $status"
}

@Preview(showBackground = true)
@Composable
fun DetailLaporanContentPreview() {
    SampahKuTheme {
        DetailLaporanContent(laporan = contohLaporan.first(), sedangMenghapus = false)
    }
}
