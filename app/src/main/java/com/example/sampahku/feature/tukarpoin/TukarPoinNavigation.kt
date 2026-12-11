package com.example.sampahku.feature.tukarpoin

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

// Navigasi fitur Tukar Poin. Pemilik: Anggota 4.
//
// Alur data antar layar:
//   Katalog --(id hadiah lewat DetailHadiahRoute)--> Detail
//   Detail  --(tanda "penukaran_baru" lewat savedStateHandle)--> Katalog
//   Katalog --> Riwayat

/** Pintu masuk fitur, dibuka dari menu Home. Layar katalog hadiah. */
@Serializable
object TukarPoinRoute

/** Detail satu hadiah. [id] dikirim dari layar katalog. */
@Serializable
data class DetailHadiahRoute(val id: Long)

/** Semua riwayat penukaran pengguna. */
@Serializable
object RiwayatTukarRoute

private const val KUNCI_PENUKARAN_BARU = "penukaran_baru"

fun NavGraphBuilder.tukarPoinGraph(navController: NavHostController) {
    composable<TukarPoinRoute> { entry ->
        // Menerima hasil dari layar detail
        val adaPenukaranBaru by entry.savedStateHandle
            .getStateFlow(KUNCI_PENUKARAN_BARU, false)
            .collectAsState()

        KatalogHadiahScreen(
            adaPenukaranBaru = adaPenukaranBaru,
            onDataBaruDiproses = { entry.savedStateHandle[KUNCI_PENUKARAN_BARU] = false },
            onBukaHadiah = { id -> navController.navigate(DetailHadiahRoute(id = id)) },
            onBukaRiwayat = { navController.navigate(RiwayatTukarRoute) },
            onKembali = { navController.popBackStack() }
        )
    }

    composable<DetailHadiahRoute> { entry ->
        // Membaca id hadiah yang dikirim dari katalog
        val route = entry.toRoute<DetailHadiahRoute>()
        DetailHadiahScreen(
            idHadiah = route.id,
            onPenukaranBerhasil = {
                // Mengirim hasil kembali ke layar katalog
                navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.set(KUNCI_PENUKARAN_BARU, true)
            },
            onKembali = { navController.popBackStack() }
        )
    }

    composable<RiwayatTukarRoute> {
        RiwayatTukarScreen(onKembali = { navController.popBackStack() })
    }
}
