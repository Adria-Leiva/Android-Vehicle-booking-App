package cat.copernic.mobile.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import cat.copernic.mobile.features.auth.ui.navigation.AuthNavGraph
import cat.copernic.mobile.main.screens.HomeScreen
import cat.copernic.mobile.features.auth.ui.LoginViewModel
import cat.copernic.mobile.features.auth.ui.RegisterViewModel

@Composable
fun AppNavGraph(
    navController: NavHostController,
    startDestination: String = AppRoutes.AUTH,
    loginViewModel: LoginViewModel,
    registerViewModel: RegisterViewModel
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // ----------------- AUTH -----------------
        composable(AppRoutes.AUTH) {
            AuthNavGraph(
                navController = navController,
                onAuthSuccess = {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(AppRoutes.AUTH) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(AppRoutes.AUTH) {
                        popUpTo(AppRoutes.AUTH) { inclusive = true }
                    }
                }
            )
        }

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