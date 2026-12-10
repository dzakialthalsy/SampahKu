package com.example.sampahku.feature.setoran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sampahku.core.ui.LayarMemuat
import com.example.sampahku.core.ui.TopBarKembali
import com.example.sampahku.ui.theme.SampahKuTheme

/** layar a: riwayat setoran.*/
@Composable
fun RiwayatSetoranScreen(
    adaPerubahan: Boolean,
    onPerubahanDiterima: () -> Unit,
    onKembali: () -> Unit,
    onTambah: () -> Unit,
    onBukaDetail: (Long) -> Unit,
    viewModel: SetoranViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // menerima hasil dari layar B / layar C lewat savedStateHandle
    LaunchedEffect(adaPerubahan) {
        if (adaPerubahan) {
            viewModel.muat()
            onPerubahanDiterima()
        }
    }

    Scaffold(
        topBar = { TopBarKembali(judul = "Setor Sampah", onKembali = onKembali) },
        floatingActionButton = {
            FloatingActionButton(onClick = onTambah) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah setoran")
            }
        }
    ) { innerPadding ->
        RiwayatSetoranContent(
            uiState = uiState,
            onCobaLagi = viewModel::muat,
            onMuatLagi = viewModel::muatLagi,
            onBukaDetail = onBukaDetail,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

/** versi stateless. */
@Composable
fun RiwayatSetoranContent(
    uiState: SetoranUiState,
    onCobaLagi: () -> Unit,
    onMuatLagi: () -> Unit,
    onBukaDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val belumAdaData = uiState.daftar.isEmpty()
    when {
        uiState.sedangMemuat && belumAdaData -> LayarMemuat(modifier)

        uiState.pesanError != null && belumAdaData -> TampilanGagalSetoran(
            pesan = uiState.pesanError,
            onCobaLagi = onCobaLagi,
            modifier = modifier
        )

        else -> Column(modifier = modifier.fillMaxSize()) {
            if (uiState.sedangMemuat) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    KartuRingkasanSetoran(
                        totalPoin = uiState.totalPoin,
                        totalBeratKg = uiState.totalBeratKg,
                        jumlahSetoran = uiState.jumlahSetoran
                    )
                }

                if (uiState.pesanError != null) {
                    item {
                        Text(
                            text = uiState.pesanError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                if (belumAdaData) {
                    item {
                        Text(
                            text = "Belum ada setoran. Tekan tombol + untuk mulai.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 48.dp)
                        )
                    }
                }

                items(uiState.daftar, key = { it.id }) { setoran ->
                    KartuSetoran(
                        setoran = setoran,
                        onClick = { onBukaDetail(setoran.id) }
                    )
                }

                // PERBAIKAN [P3]: baris bawah untuk memuat halaman berikutnya
                if (uiState.adaHalamanBerikutnya) {
                    item(key = "footer-halaman") {
                        FooterHalamanSetoran(
                            jumlahTampil = uiState.daftar.size,
                            pesanError = uiState.pesanErrorHalaman,
                            onMuatLagi = onMuatLagi
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RiwayatSetoranContentPreview() {
    SampahKuTheme {
        RiwayatSetoranContent(
            uiState = SetoranUiState(
                daftar = contohSetoran,
                totalPoin = 63,
                totalBeratKg = 7.7,
                jumlahSetoran = 3,
                sedangMemuat = false
            ),
            onCobaLagi = {},
            onMuatLagi = {},
            onBukaDetail = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RiwayatSetoranKosongPreview() {
    SampahKuTheme {
        RiwayatSetoranContent(
            uiState = SetoranUiState(sedangMemuat = false),
            onCobaLagi = {},
            onMuatLagi = {},
            onBukaDetail = {}
        )
    }
}
