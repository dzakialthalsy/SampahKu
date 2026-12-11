package com.example.sampahku.feature.tukarpoin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sampahku.core.ui.LayarMemuat
import com.example.sampahku.core.ui.TopBarKembali
import com.example.sampahku.ui.theme.SampahKuTheme

/** Layar C: semua riwayat penukaran milik pengguna dalam LazyColumn. */
@Composable
fun RiwayatTukarScreen(
    onKembali: () -> Unit,
    viewModel: RiwayatTukarViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    RiwayatTukarContent(uiState = uiState, onMuatUlang = viewModel::muat, onKembali = onKembali)
}

@Composable
fun RiwayatTukarContent(
    uiState: RiwayatTukarUiState,
    onMuatUlang: () -> Unit,
    onKembali: () -> Unit
) {
    Scaffold(
        topBar = { TopBarKembali(judul = "Riwayat Tukar Poin", onKembali = onKembali) }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when {
            uiState.sedangMemuat && uiState.riwayat.isEmpty() -> LayarMemuat(modifier)

            uiState.pesanError != null ->
                PesanTengah(uiState.pesanError, onCobaLagi = onMuatUlang, modifier = modifier)

            uiState.riwayat.isEmpty() ->
                PesanTengah("Belum ada penukaran. Pilih hadiah di katalog!", modifier = modifier)

            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = modifier.fillMaxSize()
            ) {
                items(uiState.riwayat, key = { it.id }) { penukaran ->
                    KartuRiwayat(penukaran)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RiwayatTukarContentPreview() {
    SampahKuTheme {
        RiwayatTukarContent(
            uiState = RiwayatTukarUiState(
                riwayat = listOf(
                    Penukaran(2, "u", 4, 50, "Diproses", "2026-12-10T10:21:52+00:00",
                        HadiahSingkat("Bibit Tanaman")),
                    Penukaran(1, "u", 2, 80, "Selesai", "2026-12-01T03:00:00+00:00",
                        HadiahSingkat("Tas Belanja Kain"))
                )
            ),
            onMuatUlang = {},
            onKembali = {}
        )
    }
}
