package com.example.sampahku.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sampahku.ui.theme.SampahKuTheme

/** TopAppBar dengan tombol kembali. Boleh dipakai semua fitur. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarKembali(judul: String, onKembali: () -> Unit) {
    TopAppBar(
        title = { Text(judul) },
        navigationIcon = {
            IconButton(onClick = onKembali) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
            }
        }
    )
}

/** Layar penuh dengan indikator memuat di tengah. */
@Composable
fun LayarMemuat(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

/**
 * Halaman sementara untuk fitur yang belum dikerjakan.
 * Pemilik fitur cukup mengganti pemanggilan composable ini dengan layar buatannya.
 */
@Composable
fun FiturBelumDibuat(judul: String, pemilik: String, onKembali: () -> Unit) {
    Scaffold(topBar = { TopBarKembali(judul = judul, onKembali = onKembali) }) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Fitur $judul",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Sedang dikerjakan oleh $pemilik.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FiturBelumDibuatPreview() {
    SampahKuTheme {
        FiturBelumDibuat(judul = "Setor Sampah", pemilik = "Anggota 1", onKembali = {})
    }
}
