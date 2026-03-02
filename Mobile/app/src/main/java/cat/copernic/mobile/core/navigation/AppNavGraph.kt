package cat.copernic.mobile.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import cat.copernic.mobile.features.auth.ui.navigation.authGraph  // ← Importa la extensión
import cat.copernic.mobile.main.screens.HomeScreen
import cat.copernic.mobile.features.auth.ui.LoginViewModel

@Composable
fun AppNavGraph(
    navController: NavHostController,
    startDestination: String = AppRoutes.AUTH,
    loginViewModel: LoginViewModel
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // ----------------- AUTH -----------------
        composable(AppRoutes.AUTH) {
            // En lugar de llamar a AuthNavGraph como composable,
            // navegamos directamente al login
            navController.navigate("login") {
                popUpTo(AppRoutes.AUTH) { inclusive = true }
            }
        }

        // AÑADE las rutas de auth usando la extensión
        authGraph(
            navController = navController,
            onAuthSuccess = {
                navController.navigate(AppRoutes.HOME) {
                    popUpTo(AppRoutes.AUTH) { inclusive = true }
                }
            },
            loginViewModel = loginViewModel
        )

        // ----------------- HOME -----------------
        composable(AppRoutes.HOME) {
            HomeScreen(
                navController = navController,
                onLogout = {
                    navController.navigate(AppRoutes.AUTH) {
                        popUpTo(AppRoutes.HOME) { inclusive = true }
                    }
                }
            )
        }
    }
}