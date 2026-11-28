package com.example.sampahku.feature.tukarpoin

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.sampahku.core.ui.FiturBelumDibuat
import kotlinx.serialization.Serializable

// Navigasi fitur Tukar Poin. Pemilik: Anggota 4.
// Tambahkan route lain di berkas ini, misalnya:
//   @Serializable data class DetailHadiahRoute(val id: Long)
//   @Serializable object RiwayatTukarRoute

/** Pintu masuk fitur, dibuka dari menu Home. */
@Serializable
object TukarPoinRoute

fun NavGraphBuilder.tukarPoinGraph(navController: NavHostController) {
    composable<TukarPoinRoute> {
        // Ganti dengan layar katalog hadiah buatanmu.
        FiturBelumDibuat(
            judul = "Tukar Poin",
            pemilik = "Anggota 4",
            onKembali = { navController.popBackStack() }
        )
    }
}
