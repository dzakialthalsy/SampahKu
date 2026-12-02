package com.example.sampahku.feature.laporan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sampahku.core.ui.LayarMemuat
import com.example.sampahku.core.ui.TopBarKembali
import com.example.sampahku.ui.theme.SampahKuTheme

@Composable
fun DaftarLaporanScreen(
    pesanMasuk: String?,
    onPesanDiterima: () -> Unit,
    onKembali: () -> Unit,
    onTambah: () -> Unit,
    onBukaDetail: (Long) -> Unit,
    viewModel: LaporanViewModel = viewModel()
) {
    val laporanState by viewModel.laporanState.collectAsState()
    val hanyaMilikSaya by viewModel.hanyaMilikSaya.collectAsState()
    val sedangMenyegarkan by viewModel.sedangMenyegarkan.collectAsState()
    val pesan by viewModel.pesan.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(pesanMasuk) {
        if (pesanMasuk != null) {
            viewModel.terimaPesan(pesanMasuk)
            onPesanDiterima()
        }
    }

    LaunchedEffect(pesan) {
        pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanSudahTampil()
        }
    }

    Scaffold(
        topBar = { TopBarKembali(judul = "Lapor Sampah Liar", onKembali = onKembali) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onTambah,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Lapor") }
            )
        }
    ) { innerPadding ->
        DaftarLaporanContent(
            laporanState = laporanState,
            hanyaMilikSaya = hanyaMilikSaya,
            sedangMenyegarkan = sedangMenyegarkan,
            milikSaya = viewModel::milikSaya,
            onUbahFilter = viewModel::ubahFilter,
            onSegarkan = viewModel::segarkan,
            onCobaLagi = viewModel::muatLaporan,
            onBukaDetail = onBukaDetail,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaftarLaporanContent(
    laporanState: UiState<List<Laporan>>,
    hanyaMilikSaya: Boolean,
    sedangMenyegarkan: Boolean,
    milikSaya: (Laporan) -> Boolean,
    onUbahFilter: (Boolean) -> Unit,
    onSegarkan: () -> Unit,
    onCobaLagi: () -> Unit,
    onBukaDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            FilterChip(
                selected = !hanyaMilikSaya,
                onClick = { onUbahFilter(false) },
                label = { Text("Semua laporan") }
            )
            FilterChip(
                selected = hanyaMilikSaya,
                onClick = { onUbahFilter(true) },
                label = { Text("Laporan saya") }
            )
        }

        when (laporanState) {
            is UiState.Loading -> LayarMemuat()
            is UiState.Error -> PesanGagal(pesan = laporanState.message, onCobaLagi = onCobaLagi)
            is UiState.Success -> PullToRefreshBox(
                isRefreshing = sedangMenyegarkan,
                onRefresh = onSegarkan,
                modifier = Modifier.fillMaxSize()
            ) {
                DaftarLaporan(
                    daftar = laporanState.data,
                    hanyaMilikSaya = hanyaMilikSaya,
                    milikSaya = milikSaya,
                    onBukaDetail = onBukaDetail
                )
            }
        }
    }
}

@Composable
fun DaftarLaporan(
    daftar: List<Laporan>,
    hanyaMilikSaya: Boolean,
    milikSaya: (Laporan) -> Boolean,
    onBukaDetail: (Long) -> Unit
) {
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (daftar.isEmpty()) {
            item {
                Text(
                    text = if (hanyaMilikSaya) {
                        "Kamu belum pernah membuat laporan. Tekan tombol Lapor untuk mulai."
                    } else {
                        "Belum ada laporan sampah liar. Jadilah yang pertama melapor."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 64.dp, start = 16.dp, end = 16.dp)
                )
            }
        }

        items(daftar, key = { it.id }) { laporan ->
            KartuLaporan(
                laporan = laporan,
                milikSaya = milikSaya(laporan),
                onClick = { onBukaDetail(laporan.id) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DaftarLaporanContentPreview() {
    SampahKuTheme {
        DaftarLaporanContent(
            laporanState = UiState.Success(contohLaporan),
            hanyaMilikSaya = false,
            sedangMenyegarkan = false,
            milikSaya = { it.userId == "a" },
            onUbahFilter = {},
            onSegarkan = {},
            onCobaLagi = {},
            onBukaDetail = {}
        )
    }
}
