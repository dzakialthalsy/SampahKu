package com.example.sampahku.feature.setoran

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.sampahku.core.ui.FiturBelumDibuat
import kotlinx.serialization.Serializable

// Navigasi fitur Setor Sampah. Pemilik: Anggota 1.
// Tambahkan route lain di berkas ini, misalnya:
//   @Serializable object TambahSetoranRoute
//   @Serializable data class DetailSetoranRoute(val id: Long)

/** Pintu masuk fitur, dibuka dari menu Home. */
@Serializable
object SetoranRoute

fun NavGraphBuilder.setoranGraph(navController: NavHostController) {
    composable<SetoranRoute> {
        // Ganti dengan layar daftar setoran buatanmu.
        FiturBelumDibuat(
            judul = "Setor Sampah",
            pemilik = "Anggota 1",
            onKembali = { navController.popBackStack() }
        )
    }
}
