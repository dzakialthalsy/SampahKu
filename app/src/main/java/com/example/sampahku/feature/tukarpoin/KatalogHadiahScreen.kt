package com.example.sampahku.feature.tukarpoin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sampahku.core.ui.LayarMemuat
import com.example.sampahku.ui.theme.SampahKuTheme

/**
 * Layar A: katalog hadiah dalam LazyVerticalGrid + sisa poin.
 *
 * @param adaPenukaranBaru dikirim balik dari layar detail setelah tukar berhasil.
 * @param onDataBaruDiproses dipanggil setelah katalog dimuat ulang, untuk mereset tanda di atas.
 */
@Composable
fun KatalogHadiahScreen(
    adaPenukaranBaru: Boolean,
    onDataBaruDiproses: () -> Unit,
    onBukaHadiah: (idHadiah: Long) -> Unit,
    onBukaRiwayat: () -> Unit,
    onKembali: () -> Unit,
    viewModel: KatalogHadiahViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Setelah kembali dari detail dan ada penukaran baru, muat ulang poin dan stok
    LaunchedEffect(adaPenukaranBaru) {
        if (adaPenukaranBaru) {
            viewModel.muat()
            onDataBaruDiproses()
        }
    }

    KatalogHadiahContent(
        uiState = uiState,
        onBukaHadiah = onBukaHadiah,
        onBukaRiwayat = onBukaRiwayat,
        onMuatUlang = viewModel::muat,
        onKembali = onKembali
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogHadiahContent(
    uiState: KatalogUiState,
    onBukaHadiah: (Long) -> Unit,
    onBukaRiwayat: () -> Unit,
    onMuatUlang: () -> Unit,
    onKembali: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tukar Poin") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = onMuatUlang) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Muat ulang")
                    }
                    IconButton(onClick = onBukaRiwayat) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Riwayat tukar")
                    }
                }
            )
        }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when {
            uiState.sedangMemuat && uiState.daftarHadiah.isEmpty() -> LayarMemuat(modifier)

            uiState.pesanError != null && uiState.daftarHadiah.isEmpty() ->
                PesanTengah(uiState.pesanError, onCobaLagi = onMuatUlang, modifier = modifier)

            else -> Column(modifier = modifier.fillMaxSize()) {
                if (uiState.sedangMemuat) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        KartuSisaPoin(sisaPoin = uiState.sisaPoin)
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "Katalog Hadiah",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    if (uiState.daftarHadiah.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            PesanTengah("Belum ada hadiah di katalog.")
                        }
                    }
                    items(uiState.daftarHadiah, key = { it.id }) { hadiah ->
                        KartuHadiah(
                            hadiah = hadiah,
                            poinCukup = uiState.sisaPoin >= hadiah.poinDibutuhkan,
                            onClick = { onBukaHadiah(hadiah.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KartuHadiah(hadiah: Hadiah, poinCukup: Boolean, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            GambarHadiah(
                url = hadiah.gambarUrl,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.3f)
            )
            Text(
                text = hadiah.nama,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = "${hadiah.poinDibutuhkan} poin",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = if (poinCukup) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (hadiah.stok > 0) "Stok ${hadiah.stok}" else "Stok habis",
                style = MaterialTheme.typography.bodySmall,
                color = if (hadiah.stok > 0) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.error
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun KatalogHadiahContentPreview() {
    SampahKuTheme {
        KatalogHadiahContent(
            uiState = KatalogUiState(
                sisaPoin = 120,
                daftarHadiah = listOf(
                    Hadiah(1, "Bibit Tanaman", null, 50, null, 40),
                    Hadiah(2, "Tas Belanja Kain", null, 80, null, 30),
                    Hadiah(3, "Tumbler Bambu", null, 150, null, 0)
                )
            ),
            onBukaHadiah = {},
            onBukaRiwayat = {},
            onMuatUlang = {},
            onKembali = {}
        )
    }
}
