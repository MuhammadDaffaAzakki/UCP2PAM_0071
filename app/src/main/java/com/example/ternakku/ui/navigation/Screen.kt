package com.example.ternakku.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object HomeKatalog : Screen("home_katalog")
    data object DetailHewan : Screen("detail_hewan/{hewanId}") {
        fun createRoute(hewanId: Int): String = "detail_hewan/$hewanId"
    }
    data object TambahHewan : Screen("tambah_hewan")
    data object EditHewan : Screen("edit_hewan/{hewanId}") {
        fun createRoute(hewanId: Int): String = "edit_hewan/$hewanId"
    }
}