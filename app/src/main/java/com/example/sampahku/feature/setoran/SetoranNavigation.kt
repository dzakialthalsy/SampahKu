package com.example.sampahku.feature.setoran

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

// navigasi fitur setor sampah

/** layar a: riwayat setoran. */
@Serializable
object SetoranRoute

/** layar b: form setor. */
@Serializable
object TambahSetoranRoute

/** layar c: detail setoran. Membawa id setoran dari Layar A. */
@Serializable
data class DetailSetoranRoute(val id: Long)

// kunci hasil yang dikembalikan ke layar a
private const val KUNCI_SETORAN_BARU = "setoran_baru"
private const val KUNCI_SETORAN_DIHAPUS = "setoran_dihapus"

fun NavGraphBuilder.setoranGraph(navController: NavHostController) {
    composable<SetoranRoute> { entry ->
        // menerima hasil dari layar b dan layar c
        val adaSetoranBaru by entry.savedStateHandle
            .getStateFlow(KUNCI_SETORAN_BARU, false)
            .collectAsState()
        val adaSetoranDihapus by entry.savedStateHandle
            .getStateFlow(KUNCI_SETORAN_DIHAPUS, false)
            .collectAsState()

        RiwayatSetoranScreen(
            adaPerubahan = adaSetoranBaru || adaSetoranDihapus,
            onPerubahanDiterima = {
                entry.savedStateHandle[KUNCI_SETORAN_BARU] = false
                entry.savedStateHandle[KUNCI_SETORAN_DIHAPUS] = false
            },
            onKembali = { navController.popBackStack() },
            onTambah = { navController.navigate(TambahSetoranRoute) },
            onBukaDetail = { id -> navController.navigate(DetailSetoranRoute(id)) }
        )
    }

    composable<TambahSetoranRoute> {
        TambahSetoranScreen(
            onKembali = { navController.popBackStack() },
            onTersimpan = {
                // Mengirim hasil "setoran_baru" = true kembali ke Layar A
                navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.set(KUNCI_SETORAN_BARU, true)
                navController.popBackStack()
            }
        )
    }

    composable<DetailSetoranRoute> { entry ->
        val route = entry.toRoute<DetailSetoranRoute>()
        DetailSetoranScreen(
            idSetoran = route.id,
            onKembali = { navController.popBackStack() },
            onDihapus = {
                navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.set(KUNCI_SETORAN_DIHAPUS, true)
                navController.popBackStack()
            }
        )
    }
}
