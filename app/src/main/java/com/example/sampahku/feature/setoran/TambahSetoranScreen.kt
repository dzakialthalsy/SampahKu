package com.example.sampahku.feature.setoran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sampahku.core.ui.TopBarKembali
import com.example.sampahku.ui.theme.SampahKuTheme

/** layar B: form setor. */
@Composable
fun TambahSetoranScreen(
    onKembali: () -> Unit,
    onTersimpan: () -> Unit,
    viewModel: TambahSetoranViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.tersimpan) {
        if (uiState.tersimpan) {
            viewModel.navigasiSelesai()
            onTersimpan()
        }
    }

    Scaffold(topBar = { TopBarKembali(judul = "Setor Sampah Baru", onKembali = onKembali) }) { innerPadding ->
        TambahSetoranContent(
            uiState = uiState,
            onPilihJenis = viewModel::pilihJenis,
            onBeratBerubah = viewModel::ubahBerat,
            onCatatanBerubah = viewModel::ubahCatatan,
            onSimpan = viewModel::simpan,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

/** versi stateless. */
@Composable
fun TambahSetoranContent(
    uiState: FormSetoranUiState,
    onPilihJenis: (JenisSampah) -> Unit,
    onBeratBerubah: (String) -> Unit,
    onCatatanBerubah: (String) -> Unit,
    onSimpan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val aktif = !uiState.sedangMenyimpan

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Jenis sampah", style = MaterialTheme.typography.titleSmall)

        // pilihan jenis sampah
        Column(modifier = Modifier.selectableGroup()) {
            JenisSampah.entries.forEach { jenis ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = uiState.jenis == jenis,
                            enabled = aktif,
                            role = Role.RadioButton,
                            onClick = { onPilihJenis(jenis) }
                        )
                        .padding(vertical = 4.dp)
                ) {
                    RadioButton(selected = uiState.jenis == jenis, onClick = null, enabled = aktif)
                    Text(
                        text = jenis.label,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                    )
                    Text(
                        text = "${jenis.poinPerKg} poin/kg",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        OutlinedTextField(
            value = uiState.beratTeks,
            onValueChange = onBeratBerubah,
            label = { Text("Berat") },
            placeholder = { Text("Contoh: 2,5") },
            suffix = { Text("kg") },
            singleLine = true,
            enabled = aktif,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = uiState.catatan,
            onValueChange = onCatatanBerubah,
            label = { Text("Catatan (opsional)") },
            placeholder = { Text("Contoh: botol air mineral") },
            minLines = 2,
            maxLines = 4,
            enabled = aktif,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth()
        )

        // perkiraan poin
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Perkiraan poin",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${uiState.perkiraanPoin} poin",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // pesan bila input salah atau gagal menyimpan
        if (uiState.pesanError != null) {
            Text(
                text = uiState.pesanError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = onSimpan,
            enabled = aktif,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .height(48.dp)
        ) {
            if (uiState.sedangMenyimpan) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = LocalContentColor.current
                )
                Spacer(Modifier.width(12.dp))
                Text("Menyimpan...")
            } else {
                Text("Simpan")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TambahSetoranContentPreview() {
    SampahKuTheme {
        TambahSetoranContent(
            uiState = FormSetoranUiState(
                jenis = JenisSampah.PLASTIK,
                beratTeks = "2,5",
                perkiraanPoin = 25
            ),
            onPilihJenis = {},
            onBeratBerubah = {},
            onCatatanBerubah = {},
            onSimpan = {}
        )
    }
}
