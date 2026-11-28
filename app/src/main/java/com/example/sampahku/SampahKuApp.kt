package com.example.sampahku

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sampahku.core.data.SupabaseProvider
import com.example.sampahku.core.ui.LayarMemuat
import com.example.sampahku.feature.auth.SesiViewModel
import com.example.sampahku.navigation.SampahKuNavHost
import io.github.jan.supabase.auth.status.SessionStatus

/** Composable paling atas: memeriksa konfigurasi dan sesi, lalu menampilkan NavHost. */
@Composable
fun SampahKuApp() {
    if (!SupabaseProvider.sudahDikonfigurasi) {
        LayarBelumDikonfigurasi()
        return
    }

    val sesiViewModel: SesiViewModel = viewModel()
    val statusSesi by sesiViewModel.statusSesi.collectAsState()

    if (statusSesi is SessionStatus.Initializing) {
        // Supabase sedang membaca sesi tersimpan di perangkat
        LayarMemuat()
        return
    }

    val sudahLogin = statusSesi !is SessionStatus.NotAuthenticated
    // Halaman awal ditentukan sekali saja dan tetap sama saat layar diputar
    val mulaiDariHome = rememberSaveable { sudahLogin }

    SampahKuNavHost(mulaiDariHome = mulaiDariHome, sudahLogin = sudahLogin)
}

@Composable
private fun LayarBelumDikonfigurasi() {
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("Supabase belum diatur", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Tambahkan SUPABASE_URL dan SUPABASE_ANON_KEY ke berkas local.properties, " +
                    "lalu klik Sync Project dan jalankan ulang aplikasi. Panduannya ada di README.md.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
