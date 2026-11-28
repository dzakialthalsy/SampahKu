package com.example.sampahku.feature.laporan

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.sampahku.core.ui.FiturBelumDibuat
import kotlinx.serialization.Serializable

// Navigasi fitur Lapor Sampah Liar. Pemilik: Anggota 2.
// Tambahkan route lain di berkas ini, misalnya:
//   @Serializable object TambahLaporanRoute
//   @Serializable data class DetailLaporanRoute(val id: Long)

/** Pintu masuk fitur, dibuka dari menu Home. */
@Serializable
object LaporanRoute

fun NavGraphBuilder.laporanGraph(navController: NavHostController) {
    composable<LaporanRoute> {
        // Ganti dengan layar daftar laporan buatanmu.
        FiturBelumDibuat(
            judul = "Lapor Sampah Liar",
            pemilik = "Anggota 2",
            onKembali = { navController.popBackStack() }
        )
    }
}
