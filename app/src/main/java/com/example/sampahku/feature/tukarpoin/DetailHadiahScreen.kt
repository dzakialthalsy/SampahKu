package com.example.sampahku.feature.tukarpoin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.sampahku.core.ui.TopBarKembali
import com.example.sampahku.ui.theme.SampahKuTheme

/**
 * Layar B: detail hadiah, tombol tukar, dan riwayat tukar untuk hadiah ini.
 *
 * @param idHadiah data yang dikirim dari layar katalog lewat DetailHadiahRoute.
 * @param onPenukaranBerhasil mengirim hasil kembali ke katalog supaya poin dan stok dimuat ulang.
 */
@Composable
fun DetailHadiahScreen(
    idHadiah: Long,
    onPenukaranBerhasil: () -> Unit,
    onKembali: () -> Unit,
    viewModel: DetailHadiahViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(idHadiah) { viewModel.mulai(idHadiah) }

    LaunchedEffect(uiState.adaPenukaranBaru) {
        if (uiState.adaPenukaranBaru) onPenukaranBerhasil()
    }

    LaunchedEffect(uiState.pesan) {
        uiState.pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanSudahTampil()
        }
    }

    Scaffold(
        topBar = { TopBarKembali(judul = "Detail Hadiah", onKembali = onKembali) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        if (uiState.hadiah == null) {
            if (uiState.sedangMemuat) {
                LayarMemuat(Modifier.padding(innerPadding))
            } else {
                PesanTengah(
                    pesan = "Hadiah tidak bisa dimuat.",
                    onCobaLagi = viewModel::muat,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        } else {
            DetailHadiahContent(
                uiState = uiState,
                onTukar = viewModel::tukar,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
fun DetailHadiahContent(
    uiState: DetailHadiahUiState,
    onTukar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hadiah = uiState.hadiah ?: return
    // rememberSaveable: dialog tetap terbuka walau layar diputar
    var tampilkanKonfirmasi by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            GambarHadiah(
                url = hadiah.gambarUrl,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            )
        }
        item {
            Column {
                Text(
                    text = hadiah.nama,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${hadiah.poinDibutuhkan} poin  •  Stok ${hadiah.stok}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )
                if (!hadiah.deskripsi.isNullOrBlank()) {
                    Text(
                        text = hadiah.deskripsi,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
        item { KartuSisaPoin(sisaPoin = uiState.sisaPoin) }
        item {
            Button(
                onClick = { tampilkanKonfirmasi = true },
                enabled = !uiState.sedangMenukar && uiState.poinCukup && uiState.stokAda,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    when {
                        uiState.sedangMenukar -> "Menukar..."
                        !uiState.stokAda -> "Stok habis"
                        !uiState.poinCukup ->
                            "Poin kurang ${hadiah.poinDibutuhkan - uiState.sisaPoin} lagi"
                        else -> "Tukar ${hadiah.poinDibutuhkan} poin"
                    }
                )
            }
        }
        item {
            Text(
                text = "Riwayat tukar hadiah ini",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        if (uiState.riwayat.isEmpty()) {
            item { PesanTengah("Kamu belum pernah menukar hadiah ini.") }
        }
        items(uiState.riwayat, key = { it.id }) { penukaran ->
            KartuRiwayat(penukaran)
        }
    }

    if (tampilkanKonfirmasi) {
        AlertDialog(
            onDismissRequest = { tampilkanKonfirmasi = false },
            title = { Text("Tukar poin?") },
            text = {
                Text(
                    "Tukar ${hadiah.poinDibutuhkan} poin dengan ${hadiah.nama}? " +
                        "Sisa poinmu nanti ${uiState.sisaPoin - hadiah.poinDibutuhkan}."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    tampilkanKonfirmasi = false
                    onTukar()
                }) { Text("Tukar") }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanKonfirmasi = false }) { Text("Batal") }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DetailHadiahContentPreview() {
    SampahKuTheme {
        DetailHadiahContent(
            uiState = DetailHadiahUiState(
                hadiah = Hadiah(1, "Tumbler Bambu", "Tumbler ramah lingkungan 500 ml", 150, null, 20),
                sisaPoin = 200,
                sedangMemuat = false,
                riwayat = listOf(
                    Penukaran(1, "u", 1, 150, "Diproses", "2026-12-10T10:21:52+00:00",
                        HadiahSingkat("Tumbler Bambu"))
                )
            ),
            onTukar = {}
        )
    }
}
