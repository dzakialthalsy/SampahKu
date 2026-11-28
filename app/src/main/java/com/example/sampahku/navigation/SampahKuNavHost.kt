package com.example.sampahku.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.sampahku.feature.auth.LoginScreen
import com.example.sampahku.feature.auth.RegisterScreen
import com.example.sampahku.feature.home.HomeScreen
import com.example.sampahku.feature.jemput.jemputGraph
import com.example.sampahku.feature.laporan.laporanGraph
import com.example.sampahku.feature.profil.ProfilScreen
import com.example.sampahku.feature.setoran.setoranGraph
import com.example.sampahku.feature.tukarpoin.tukarPoinGraph

/**
 * NavHost utama. Route fitur anggota didaftarkan lewat xxxGraph(navController)
 * di bagian bawah, jadi tiap anggota cukup menyunting berkas Navigation di
 * folder fiturnya sendiri tanpa menyentuh berkas ini.
 *
 * @param sudahLogin status sesi terbaru. Bila berubah menjadi false
 *        (logout atau sesi habis), pengguna dikembalikan ke halaman Login.
 */
@Composable
fun SampahKuNavHost(
    mulaiDariHome: Boolean,
    sudahLogin: Boolean,
    navController: NavHostController = rememberNavController()
) {
    LaunchedEffect(sudahLogin) {
        val tujuan = navController.currentBackStackEntry?.destination
        val diHalamanAuth = tujuan == null ||
            tujuan.hasRoute<LoginRoute>() || tujuan.hasRoute<RegisterRoute>()
        if (!sudahLogin && !diHalamanAuth) {
            navController.navigate(LoginRoute()) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (mulaiDariHome) HomeRoute else LoginRoute()
    ) {
        composable<LoginRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<LoginRoute>()
            LoginScreen(
                emailAwal = route.email,
                onLoginBerhasil = {
                    navController.navigate(HomeRoute) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onKeRegister = { navController.navigate(RegisterRoute) }
            )
        }

        composable<RegisterRoute> {
            RegisterScreen(
                onRegisterBerhasil = { hasil ->
                    // Kirim email ke halaman Login supaya pengguna tidak mengetik ulang
                    val tujuan = if (hasil.langsungLogin) HomeRoute else LoginRoute(email = hasil.email)
                    navController.navigate(tujuan) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onKembali = { navController.popBackStack() }
            )
        }

        composable<HomeRoute> {
            HomeScreen(
                onBukaFitur = { route -> navController.navigate(route) },
                onBukaProfil = { navController.navigate(ProfilRoute) }
            )
        }

        composable<ProfilRoute> {
            ProfilScreen(onKembali = { navController.popBackStack() })
        }

        // Fitur anggota
        setoranGraph(navController)
        laporanGraph(navController)
        jemputGraph(navController)
        tukarPoinGraph(navController)
    }
}
