package com.example.sampahku.feature.jemput

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.sampahku.core.ui.FiturBelumDibuat
import kotlinx.serialization.Serializable

// Navigasi fitur Jemput Sampah. Pemilik: Anggota 3.
// Tambahkan route lain di berkas ini, misalnya:
//   @Serializable object BookingJemputRoute
//   @Serializable data class DetailJemputRoute(val id: Long)

/** Pintu masuk fitur, dibuka dari menu Home. */
@Serializable
object JemputRoute

fun NavGraphBuilder.jemputGraph(navController: NavHostController) {
    composable<JemputRoute> {
        // Ganti dengan layar daftar jadwal penjemputan buatanmu.
        FiturBelumDibuat(
            judul = "Jemput Sampah",
            pemilik = "Anggota 3",
            onKembali = { navController.popBackStack() }
        )
    }
}
