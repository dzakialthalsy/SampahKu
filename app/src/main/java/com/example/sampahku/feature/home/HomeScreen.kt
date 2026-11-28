package com.example.sampahku.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sampahku.feature.jemput.JemputRoute
import com.example.sampahku.feature.laporan.LaporanRoute
import com.example.sampahku.feature.profil.FotoProfil
import com.example.sampahku.feature.setoran.SetoranRoute
import com.example.sampahku.feature.tukarpoin.TukarPoinRoute
import com.example.sampahku.ui.theme.SampahKuTheme

/** Satu kartu menu di Home. [route] adalah pintu masuk fitur anggota. */
data class MenuFitur(
    val judul: String,
    val deskripsi: String,
    val ikon: ImageVector,
    val route: Any
)

val daftarMenu = listOf(
    MenuFitur("Setor Sampah", "Catat setoran dan kumpulkan poin", Icons.Filled.Delete, SetoranRoute),
    MenuFitur("Lapor Sampah Liar", "Kirim foto tumpukan sampah", Icons.Filled.Warning, LaporanRoute),
    MenuFitur("Jemput Sampah", "Pesan jadwal penjemputan", Icons.Filled.DateRange, JemputRoute),
    MenuFitur("Tukar Poin", "Tukar poin dengan hadiah", Icons.Filled.ShoppingCart, TukarPoinRoute)
)

@Composable
fun HomeScreen(
    onBukaFitur: (route: Any) -> Unit,
    onBukaProfil: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Muat ulang setiap kali Home tampil (misalnya setelah kembali dari Profil)
    LaunchedEffect(Unit) { viewModel.muatProfil() }

    HomeContent(
        uiState = uiState,
        onBukaFitur = onBukaFitur,
        onBukaProfil = onBukaProfil
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    uiState: HomeUiState,
    onBukaFitur: (route: Any) -> Unit,
    onBukaProfil: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SampahKu", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onBukaProfil) {
                        FotoProfil(
                            url = uiState.profil?.fotoUrl,
                            sedangMengunggah = false,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(modifier = Modifier.padding(bottom = 8.dp)) {
                    val nama = uiState.profil?.nama?.takeIf { it.isNotBlank() } ?: "Sahabat Lingkungan"
                    Text(
                        text = "Halo, $nama!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Yuk, pilah dan tabung sampahmu hari ini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(daftarMenu, key = { it.judul }) { menu ->
                KartuMenu(menu = menu, onClick = { onBukaFitur(menu.route) })
            }
        }
    }
}

@Composable
fun KartuMenu(menu: MenuFitur, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(
                imageVector = menu.ikon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = menu.judul,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(top = 12.dp)
            )
            Text(
                text = menu.deskripsi,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeContentPreview() {
    SampahKuTheme {
        HomeContent(uiState = HomeUiState(), onBukaFitur = {}, onBukaProfil = {})
    }
}
