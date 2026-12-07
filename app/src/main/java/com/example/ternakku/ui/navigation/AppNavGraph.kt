package com.example.ternakku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui.screen.auth.LoginScreen
import com.example.ternakku.ui.screen.auth.RegisterScreen
import com.example.ternakku.ui.screen.hewan.DetailHewanScreen
import com.example.ternakku.ui.screen.hewan.FormHewanScreen
import com.example.ternakku.ui.screen.hewan.HomeKatalogScreen
import com.example.ternakku.ui.viewmodel.AppViewModelFactory
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.HewanViewModel

@Composable
fun AppNavGraph(
    factory: AppViewModelFactory,
    navController: NavHostController = rememberNavController()
) {
    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val hewanViewModel: HewanViewModel = viewModel(factory = factory)

    val startDestination = if (authViewModel.isLoggedIn()) {
        Screen.HomeKatalog.route
    } else {
        Screen.Login.route
    }

    val handleUnauthorized: () -> Unit = {
        authViewModel.logout()
        navController.navigate(Screen.Login.route) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.HomeKatalog.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.HomeKatalog.route) {
            HomeKatalogScreen(
                authViewModel = authViewModel,
                hewanViewModel = hewanViewModel,
                onNavigateToDetail = { hewanId ->
                    navController.navigate(Screen.DetailHewan.createRoute(hewanId))
                },
                onNavigateToTambah = {
                    navController.navigate(Screen.TambahHewan.route)
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.DetailHewan.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            DetailHewanScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.EditHewan.createRoute(id))
                },
                onUnauthorized = handleUnauthorized
            )
        }

        composable(Screen.TambahHewan.route) {
            FormHewanScreen(
                hewanId = null,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onUnauthorized = handleUnauthorized
            )
        }

        composable(
            route = Screen.EditHewan.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            FormHewanScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onUnauthorized = handleUnauthorized
            )
        }
    }
}