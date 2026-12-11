package com.example.sampahku.feature.profil

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.sampahku.core.ui.LayarMemuat
import com.example.sampahku.core.ui.TopBarKembali
import com.example.sampahku.ui.theme.SampahKuTheme

@Composable
fun ProfilScreen(
    onKembali: () -> Unit,
    viewModel: ProfilViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    BackHandler(enabled = uiState.sedangKeluar) {}

    // Photo Picker bawaan Android: tidak perlu izin akses galeri
    val pemilihFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.unggahFoto(uri)
    }

    LaunchedEffect(uiState.pesan) {
        uiState.pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanSudahTampil()
        }
    }

    Scaffold(
        topBar = {
            TopBarKembali(judul = "Profil Saya") {
                if (!viewModel.uiState.value.sedangKeluar) onKembali()
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        if (uiState.sedangMemuat && uiState.profil == null) {
            LayarMemuat(Modifier.padding(innerPadding))
        } else {
            ProfilContent(
                uiState = uiState,
                onGantiFoto = {
                    pemilihFoto.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onNamaBerubah = viewModel::ubahNamaInput,
                onSimpanNama = viewModel::simpanNama,
                onLogout = viewModel::logout,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
fun ProfilContent(
    uiState: ProfilUiState,
    onGantiFoto: () -> Unit,
    onNamaBerubah: (String) -> Unit,
    onSimpanNama: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FotoProfil(
            url = uiState.profil?.fotoUrl,
            sedangMengunggah = uiState.sedangMengunggah,
            modifier = Modifier.size(120.dp)
        )
        OutlinedButton(
            onClick = onGantiFoto,
            enabled = !uiState.sedangMengunggah && !uiState.sedangKeluar,
            modifier = Modifier.padding(top = 12.dp)
        ) {
            Text(if (uiState.profil?.fotoUrl == null) "Unggah Foto" else "Ganti Foto")
        }

        Text(
            text = uiState.email,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
        )

        OutlinedTextField(
            value = uiState.namaInput,
            onValueChange = onNamaBerubah,
            label = { Text("Nama") },
            enabled = !uiState.sedangKeluar,
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = onSimpanNama,
            enabled = !uiState.sedangKeluar && !uiState.sedangMenyimpan &&
                uiState.namaInput.trim() != uiState.profil?.nama,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            Text(if (uiState.sedangMenyimpan) "Menyimpan..." else "Simpan Nama")
        }

        Spacer(Modifier.height(48.dp))

        OutlinedButton(
            onClick = onLogout,
            enabled = !uiState.sedangKeluar,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (uiState.sedangKeluar) "Sedang keluar..." else "Keluar")
        }
    }
}

/** Foto bulat dari Cloud Storage. Bila belum ada foto, tampil ikon orang. */
@Composable
fun FotoProfil(url: String?, sedangMengunggah: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = "Foto profil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.fillMaxSize(0.6f)
            )
        }
        if (sedangMengunggah) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfilContentPreview() {
    SampahKuTheme {
        ProfilContent(
            uiState = ProfilUiState(
                profil = Profil(id = "1", nama = "Budi"),
                email = "budi@contoh.com",
                namaInput = "Budi",
                sedangMemuat = false
            ),
            onGantiFoto = {},
            onNamaBerubah = {},
            onSimpanNama = {},
            onLogout = {}
        )
    }
}
