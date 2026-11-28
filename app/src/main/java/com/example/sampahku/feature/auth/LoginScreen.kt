package com.example.sampahku.feature.auth

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sampahku.ui.theme.SampahKuTheme

/** Versi stateful: mengambil state dari LoginViewModel. */
@Composable
fun LoginScreen(
    emailAwal: String?,
    onLoginBerhasil: () -> Unit,
    onKeRegister: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(emailAwal) { viewModel.isiEmailAwal(emailAwal) }

    LaunchedEffect(uiState.berhasil) {
        if (uiState.berhasil) {
            viewModel.navigasiSelesai()
            onLoginBerhasil()
        }
    }

    LoginContent(
        uiState = uiState,
        infoAtas = if (emailAwal != null) {
            "Akun berhasil dibuat. Konfirmasi email kamu dulu, lalu login."
        } else {
            null
        },
        onEmailBerubah = viewModel::ubahEmail,
        onPasswordBerubah = viewModel::ubahPassword,
        onLogin = viewModel::login,
        onKeRegister = onKeRegister
    )
}

/** Versi stateless: hanya menampilkan state dan meneruskan event ke atas. */
@Composable
fun LoginContent(
    uiState: LoginUiState,
    infoAtas: String?,
    onEmailBerubah: (String) -> Unit,
    onPasswordBerubah: (String) -> Unit,
    onLogin: () -> Unit,
    onKeRegister: () -> Unit
) {
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "SampahKu",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Bank sampah digital untuk lingkungan yang lebih bersih",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
            )

            if (infoAtas != null) {
                Text(
                    text = infoAtas,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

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
                label = "Password",
                imeAction = ImeAction.Done
            )

            if (uiState.pesanError != null) {
                Text(
                    text = uiState.pesanError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                )
            }

            Button(
                onClick = onLogin,
                enabled = !uiState.sedangMemuat,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
                    .height(48.dp)
            ) {
                if (uiState.sedangMemuat) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Masuk")
                }
            }

            TextButton(onClick = onKeRegister, modifier = Modifier.padding(top = 8.dp)) {
                Text("Belum punya akun? Daftar")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginContentPreview() {
    SampahKuTheme {
        LoginContent(
            uiState = LoginUiState(email = "budi@contoh.com"),
            infoAtas = null,
            onEmailBerubah = {},
            onPasswordBerubah = {},
            onLogin = {},
            onKeRegister = {}
        )
    }
}
