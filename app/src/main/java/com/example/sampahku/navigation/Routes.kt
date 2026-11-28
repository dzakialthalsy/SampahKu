package com.example.sampahku.navigation

import kotlinx.serialization.Serializable

// Route bersama (fondasi). Route tiap fitur ada di folder fiturnya masing-masing,
// contohnya feature/setoran/SetoranNavigation.kt.

/** Halaman login. [email] terisi otomatis bila datang dari halaman register. */
@Serializable
data class LoginRoute(val email: String? = null)

@Serializable
object RegisterRoute

@Serializable
object HomeRoute

@Serializable
object ProfilRoute
