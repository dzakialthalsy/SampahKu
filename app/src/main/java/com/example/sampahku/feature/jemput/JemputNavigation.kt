package com.example.sampahku.feature.jemput

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

/** layar jadwal jemput saya, fitur dari menu home*/
@Serializable
object JemputRoute

/** layar form booking. */
@Serializable
object BookingJemputRoute

/** layar detail jadwal. id jadwal dari Layar jadwal jemput */
@Serializable
data class DetailJemputRoute(val id: Long)

// kunci hasil yang dikembalikan ke layar jadwal jemput lewat savedStateHandle
private const val KUNCI_JEMPUT_BARU = "jemput_baru"
private const val KUNCI_JEMPUT_BERUBAH = "jemput_berubah"

fun NavGraphBuilder.jemputGraph(navController: NavHostController) {
    composable<JemputRoute> { entry ->
        // menerima hasil dari Layar booking dan layar detail jadwal
        val adaJadwalBaru by entry.savedStateHandle
            .getStateFlow(KUNCI_JEMPUT_BARU, false)
            .collectAsState()
        val adaJadwalBerubah by entry.savedStateHandle
            .getStateFlow(KUNCI_JEMPUT_BERUBAH, false)
            .collectAsState()

        JadwalJemputScreen(
            adaPerubahan = adaJadwalBaru || adaJadwalBerubah,
            onPerubahanDiterima = {
                entry.savedStateHandle[KUNCI_JEMPUT_BARU] = false
                entry.savedStateHandle[KUNCI_JEMPUT_BERUBAH] = false
            },
            onKembali = { navController.popBackStack() },
            onBooking = { navController.navigate(BookingJemputRoute) },
            onBukaDetail = { id -> navController.navigate(DetailJemputRoute(id)) }
        )
    }

    composable<BookingJemputRoute> {
        BookingJemputScreen(
            onKembali = { navController.popBackStack() },
            onTersimpan = {
                // mengirim hasil "jemput_baru" = true kembali ke layar jadwal jemput
                navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.set(KUNCI_JEMPUT_BARU, true)
                navController.popBackStack()
            }
        )
    }

    composable<DetailJemputRoute> { entry ->
        // membaca id yang dikirim dari layar jadwal saya
        val route = entry.toRoute<DetailJemputRoute>()
        DetailJemputScreen(
            idJadwal = route.id,
            onKembali = { navController.popBackStack() },
            onDibatalkan = {
                // layar detail jemput tetap terbuka (status baru terlihat), layar jadwal jemput dimuat ulang saat kembali
                navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.set(KUNCI_JEMPUT_BERUBAH, true)
            }
        )
    }
}
