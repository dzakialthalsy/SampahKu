package com.example.sampahku.feature.jemput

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

    // menerima hasil dari layar booking jemput / layar detail jemput lewat savedStateHandle
    LaunchedEffect(adaPerubahan) {
        if (adaPerubahan) {
            viewModel.muat()
            onPerubahanDiterima()
        }
    }

    Scaffold(
        topBar = { TopBarKembali(judul = "Jemput Sampah", onKembali = onKembali) },
        floatingActionButton = {
            FloatingActionButton(onClick = onBooking) {
                Icon(Icons.Filled.Add, contentDescription = "Pesan penjemputan")
            }
        }
    ) { innerPadding ->
        JadwalJemputContent(
            uiState = uiState,
            onCobaLagi = viewModel::muat,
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
    onBukaDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val belumAdaData = uiState.daftar.isEmpty()
    when {
        // memuat pertama kali
        uiState.sedangMemuat && belumAdaData -> LayarMemuat(modifier)

        // gagal dan belum ada data yang bisa ditampilkan
        uiState.pesanError != null && belumAdaData -> TampilanGagalJemput(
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
                    Text(
                        text = "Jadwal saya",
                        style = MaterialTheme.typography.titleMedium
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
                            text = "Belum ada jadwal penjemputan. Tekan tombol + untuk memesan.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 48.dp)
                        )
                    }
                }

                items(uiState.daftar, key = { it.id }) { jadwal ->
                    KartuJemput(
                        jadwal = jadwal,
                        onClick = { onBukaDetail(jadwal.id) }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun JadwalJemputContentPreview() {
    SampahKuTheme {
        JadwalJemputContent(
            uiState = JemputUiState(daftar = contohJemput, sedangMemuat = false),
            onCobaLagi = {},
            onBukaDetail = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun JadwalJemputKosongPreview() {
    SampahKuTheme {
        JadwalJemputContent(
            uiState = JemputUiState(sedangMemuat = false),
            onCobaLagi = {},
            onBukaDetail = {}
        )
    }
}
