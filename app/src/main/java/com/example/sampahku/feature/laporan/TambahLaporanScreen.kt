package com.example.sampahku.feature.laporan

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.sampahku.core.ui.TopBarKembali
import com.example.sampahku.ui.theme.SampahKuTheme

@Composable
fun TambahLaporanScreen(
    onKembali: () -> Unit,
    onTerkirim: () -> Unit,
    viewModel: TambahLaporanViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val pemilihFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        viewModel.pilihFoto(uri)
    }

    LaunchedEffect(uiState.terkirim) {
        if (uiState.terkirim) {
            viewModel.navigasiSelesai()
            onTerkirim()
        }
    }

    Scaffold(topBar = { TopBarKembali(judul = "Buat Laporan", onKembali = onKembali) }) { innerPadding ->
        TambahLaporanContent(
            uiState = uiState,
            onPilihFoto = {
                pemilihFoto.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onJudulBerubah = viewModel::ubahJudul,
            onLokasiBerubah = viewModel::ubahLokasi,
            onDeskripsiBerubah = viewModel::ubahDeskripsi,
            onKirim = viewModel::kirimLaporan,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun TambahLaporanContent(
    uiState: FormLaporanUiState,
    onPilihFoto: () -> Unit,
    onJudulBerubah: (String) -> Unit,
    onLokasiBerubah: (String) -> Unit,
    onDeskripsiBerubah: (String) -> Unit,
    onKirim: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        KotakFoto(
            fotoUri = uiState.fotoUri,
            aktif = !uiState.sedangMengirim,
            onClick = onPilihFoto
        )

        OutlinedTextField(
            value = uiState.judul,
            onValueChange = onJudulBerubah,
            label = { Text("Judul laporan") },
            placeholder = { Text("Contoh: Tumpukan plastik di pinggir sungai") },
            supportingText = {
                Text("${uiState.judul.length}/${TambahLaporanViewModel.BATAS_JUDUL}")
            },
            singleLine = true,
            enabled = !uiState.sedangMengirim,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = uiState.lokasi,
            onValueChange = onLokasiBerubah,
            label = { Text("Lokasi") },
            placeholder = { Text("Nama jalan atau patokan terdekat") },
            leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
            singleLine = true,
            enabled = !uiState.sedangMengirim,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = uiState.deskripsi,
            onValueChange = onDeskripsiBerubah,
            label = { Text("Keterangan (opsional)") },
            placeholder = { Text("Jenis sampah, sudah berapa lama, dan lainnya") },
            minLines = 3,
            maxLines = 6,
            enabled = !uiState.sedangMengirim,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth()
        )

        if (uiState.pesanError != null) {
            Text(
                text = uiState.pesanError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = onKirim,
            enabled = !uiState.sedangMengirim,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .height(48.dp)
        ) {
            if (uiState.sedangMengirim) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = LocalContentColor.current
                )
                Spacer(Modifier.width(12.dp))
                Text("Mengirim...")
            } else {
                Text("Kirim Laporan")
            }
        }
    }
}

@Composable
fun KotakFoto(fotoUri: Uri?, aktif: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(enabled = aktif, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (fotoUri != null) {
            AsyncImage(
                model = fotoUri,
                contentDescription = "Foto yang dipilih",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
            ) {
                Text(
                    text = "Ganti foto",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = "Tambah foto",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Foto tumpukan sampah yang kamu temukan",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TambahLaporanContentPreview() {
    SampahKuTheme {
        TambahLaporanContent(
            uiState = FormLaporanUiState(
                judul = "Tumpukan plastik di pinggir sungai",
                lokasi = "Jl. Sukarno Hatta, dekat jembatan"
            ),
            onPilihFoto = {},
            onJudulBerubah = {},
            onLokasiBerubah = {},
            onDeskripsiBerubah = {},
            onKirim = {}
        )
    }
}
