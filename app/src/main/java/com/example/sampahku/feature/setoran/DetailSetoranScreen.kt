package com.example.sampahku.feature.setoran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sampahku.core.ui.LayarMemuat
import com.example.sampahku.core.ui.TopBarKembali
import com.example.sampahku.ui.theme.SampahKuTheme

/** layar c: detail setoran. [idSetoran] dikirim dari Layar a lewat route. */
@Composable
fun DetailSetoranScreen(
    idSetoran: Long,
    onKembali: () -> Unit,
    onDihapus: () -> Unit,
    viewModel: DetailSetoranViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var tampilkanDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(idSetoran) { viewModel.muat(idSetoran) }

    LaunchedEffect(uiState.terhapus) {
        if (uiState.terhapus) {
            viewModel.navigasiSelesai()
            onDihapus()
        }
    }

    Scaffold(topBar = { TopBarKembali(judul = "Detail Setoran", onKembali = onKembali) }) { innerPadding ->
        val setoran = uiState.setoran
        when {
            uiState.sedangMemuat -> LayarMemuat(Modifier.padding(innerPadding))
            setoran == null -> TampilanGagalSetoran(
                pesan = uiState.pesanError ?: "Setoran tidak ditemukan.",
                onCobaLagi = { viewModel.muat(idSetoran, ulangi = true) },
                modifier = Modifier.padding(innerPadding)
            )
            else -> DetailSetoranContent(
                setoran = setoran,
                sedangMenghapus = uiState.sedangMenghapus,
                pesanError = uiState.pesanError,
                onHapus = { tampilkanDialog = true },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    if (tampilkanDialog) {
        AlertDialog(
            onDismissRequest = { tampilkanDialog = false },
            title = { Text("Hapus setoran?") },
            text = { Text("Poin dari setoran ini ikut hilang dan tidak bisa dikembalikan.") },
            confirmButton = {
                TextButton(onClick = {
                    tampilkanDialog = false
                    viewModel.hapus()
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
fun DetailSetoranContent(
    setoran: Setoran,
    sedangMenghapus: Boolean,
    pesanError: String?,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val poinPerKg = JenisSampah.dariLabel(setoran.jenisSampah)?.poinPerKg

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "+${setoran.poin} poin",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        HorizontalDivider()
        BarisInfo(label = "Jenis sampah", nilai = setoran.jenisSampah)
        BarisInfo(label = "Berat", nilai = formatBerat(setoran.beratKg))
        if (poinPerKg != null) {
            BarisInfo(label = "Poin per kg", nilai = "$poinPerKg")
        }
        BarisInfo(label = "Tanggal", nilai = formatTanggalSetoran(setoran.createdAt))
        BarisInfo(label = "Catatan", nilai = setoran.catatan ?: "-")
        HorizontalDivider()

        if (pesanError != null) {
            Text(text = pesanError, color = MaterialTheme.colorScheme.error)
        }

        OutlinedButton(
            onClick = onHapus,
            enabled = !sedangMenghapus,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Delete, contentDescription = null)
            Text(
                text = if (sedangMenghapus) "Menghapus..." else "Hapus setoran",
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

@Composable
private fun BarisInfo(label: String, nilai: String) {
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
            modifier = Modifier.weight(1.5f)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DetailSetoranContentPreview() {
    SampahKuTheme {
        DetailSetoranContent(
            setoran = contohSetoran.first(),
            sedangMenghapus = false,
            pesanError = null,
            onHapus = {}
        )
    }
}
