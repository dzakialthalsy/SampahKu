package com.example.sampahku.feature.laporan

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

@Serializable
object LaporanRoute

@Serializable
object TambahLaporanRoute

@Serializable
data class DetailLaporanRoute(val id: Long)

private const val KUNCI_PESAN = "pesan_laporan"

fun NavGraphBuilder.laporanGraph(navController: NavHostController) {
    composable<LaporanRoute> { entry ->
        val pesanMasuk by entry.savedStateHandle
            .getStateFlow<String?>(KUNCI_PESAN, null)
            .collectAsState()

        DaftarLaporanScreen(
            pesanMasuk = pesanMasuk,
            onPesanDiterima = { entry.savedStateHandle[KUNCI_PESAN] = null },
            onKembali = { navController.popBackStack() },
            onTambah = { navController.navigate(TambahLaporanRoute) },
            onBukaDetail = { id -> navController.navigate(DetailLaporanRoute(id)) }
        )
    }

    composable<TambahLaporanRoute> {
        TambahLaporanScreen(
            onKembali = { navController.popBackStack() },
            onTerkirim = {
                navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.set(KUNCI_PESAN, "Laporan berhasil dikirim.")
                navController.popBackStack()
            }
        )
    }

    composable<DetailLaporanRoute> { entry ->
        val route = entry.toRoute<DetailLaporanRoute>()
        DetailLaporanScreen(
            idLaporan = route.id,
            onKembali = { navController.popBackStack() },
            onDihapus = {
                navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.set(KUNCI_PESAN, "Laporan berhasil dihapus.")
                navController.popBackStack()
            }
        )
    }
}
