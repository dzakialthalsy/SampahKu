package com.example.sampahku.feature.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sampahku.core.ui.TopBarKembali
import com.example.sampahku.ui.theme.SampahKuTheme

@Composable
fun RegisterScreen(
    onRegisterBerhasil: (HasilRegister) -> Unit,
    onKembali: () -> Unit,
    viewModel: RegisterViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.hasil) {
        uiState.hasil?.let { hasil ->
            viewModel.navigasiSelesai()
            onRegisterBerhasil(hasil)
        }
    }

    RegisterContent(
        uiState = uiState,
        onNamaBerubah = viewModel::ubahNama,
        onEmailBerubah = viewModel::ubahEmail,
        onPasswordBerubah = viewModel::ubahPassword,
        onKonfirmasiBerubah = viewModel::ubahKonfirmasiPassword,
        onDaftar = viewModel::register,
        onKembali = onKembali
    )
}

@Composable
fun RegisterContent(
    uiState: RegisterUiState,
    onNamaBerubah: (String) -> Unit,
    onEmailBerubah: (String) -> Unit,
    onPasswordBerubah: (String) -> Unit,
    onKonfirmasiBerubah: (String) -> Unit,
    onDaftar: () -> Unit,
    onKembali: () -> Unit
) {
    Scaffold(topBar = { TopBarKembali(judul = "Daftar Akun", onKembali = onKembali) }) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text(
                text = "Buat akun untuk mulai menabung sampah dan mengumpulkan poin.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            OutlinedTextField(
                value = uiState.nama,
                onValueChange = onNamaBerubah,
                label = { Text("Nama lengkap") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = uiState.email,
                onValueChange = onEmailBerubah,
                label = { Text("Email") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            KolomPassword(
                nilai = uiState.password,
                onNilaiBerubah = onPasswordBerubah,
                label = "Password (minimal 6 karakter)"
            )
            Spacer(Modifier.height(12.dp))
            KolomPassword(
                nilai = uiState.konfirmasiPassword,
                onNilaiBerubah = onKonfirmasiBerubah,
                label = "Ulangi password",
                imeAction = ImeAction.Done
            )

            if (uiState.pesanError != null) {
                Text(
                    text = uiState.pesanError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            Button(
                onClick = onDaftar,
                enabled = !uiState.sedangMemuat,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
                    .height(48.dp)
            ) {
                if (uiState.sedangMemuat) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Daftar")
                }
            }

            TextButton(onClick = onKembali, modifier = Modifier.padding(top = 8.dp)) {
                Text("Sudah punya akun? Masuk")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterContentPreview() {
    SampahKuTheme {
        RegisterContent(
            uiState = RegisterUiState(nama = "Budi", email = "budi@contoh.com"),
            onNamaBerubah = {},
            onEmailBerubah = {},
            onPasswordBerubah = {},
            onKonfirmasiBerubah = {},
            onDaftar = {},
            onKembali = {}
        )
    }
}
