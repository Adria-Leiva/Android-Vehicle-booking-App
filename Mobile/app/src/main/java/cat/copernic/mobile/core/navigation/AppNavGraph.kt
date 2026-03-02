package cat.copernic.mobile.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import cat.copernic.mobile.features.auth.ui.LoginScreen
//import cat.copernic.mobile.features.auth.ui.RegisterScreen
import cat.copernic.mobile.features.auth.ui.ForgotPasswordScreen
import cat.copernic.mobile.features.auth.ui.LoginViewModel
import cat.copernic.mobile.features.auth.ui.RegisterViewModel
import cat.copernic.mobile.features.vehicles.ui.VehicleListScreen
import cat.copernic.mobile.features.vehicles.ui.VehicleDetailScreen
import cat.copernic.mobile.features.vehicles.ui.viewmodel.VehicleViewModel
//import cat.copernic.mobile.features.reservation.ui.viewmodel.ReservationViewModel
import cat.copernic.mobile.features.profile.ui.EditProfileScreen
import cat.copernic.mobile.main.screens.HomeScreen

/**
 * ------------------- APP NAVIGATION GRAPH -------------------
 * Main navigation host that orchestrates all app screens.
 * Receives ViewModels from MainActivity and passes them down to screens.
 *
 * @param navController The navigation controller for this graph
 * @param loginViewModel ViewModel for login screen
 * @param registerViewModel ViewModel for register screen
 * @param vehicleViewModel ViewModel for vehicle screens
 */
@Composable
fun AppNavGraph(
    navController: NavHostController,
    loginViewModel: LoginViewModel,
    registerViewModel: RegisterViewModel,
    vehicleViewModel: VehicleViewModel
    //reservationViewModel: ReservationViewModel
) {
    NavHost(
        navController = navController,
        startDestination = AppRoutes.LOGIN
    ) {
        // ------------------- AUTH SECTION -------------------
        authGraph(navController, loginViewModel/*, registerViewModel*/)

        // ------------------- HOME SECTION -------------------
        composable(AppRoutes.HOME) {
            HomeScreen(
                navController = navController
            )
        }

        // ------------------- VEHICLES LIST -------------------
        composable(AppRoutes.VEHICLE_LIST) {
            VehicleListScreen(
                viewModel = vehicleViewModel,
                onVehicleClick = { id -> navController.navigate(AppRoutes.vehicleDetail(id)) },
                onBackPressed = { navController.popBackStack() }
            )
        }

        // ------------------- VEHICLE DETAIL -------------------
        composable(AppRoutes.VEHICLE_DETAIL) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            VehicleDetailScreen(
                vehicleId = id,
                viewModel = vehicleViewModel,
                onBackPressed = { navController.popBackStack() }
            )
        }

        // ------------------- PROFILE SECTION -------------------
        composable(AppRoutes.EDIT_PROFILE) {
            EditProfileScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

// ------------------- AUTH GRAPH -------------------
// Groups all authentication screens
private fun NavGraphBuilder.authGraph(
    navController: NavHostController,
    loginViewModel: LoginViewModel
    //registerViewModel: RegisterViewModel
) {
    // ------------------- LOGIN SCREEN -------------------
    composable(AppRoutes.LOGIN) {
        LoginScreen(
            viewModel = loginViewModel,
            onLoginSuccess = { navController.navigate(AppRoutes.HOME) },
            onForgotPassword = { navController.navigate(AppRoutes.FORGOT_PASSWORD) },
            onRegisterClick = { navController.navigate(AppRoutes.REGISTER) }
        )
    }

    // ------------------- REGISTER SCREEN -------------------
    /*composable(AppRoutes.REGISTER) {
        RegisterScreen(
            navController = navController,
            viewModel = registerViewModel,
            onBackToLogin = { navController.popBackStack() }
        )
    }*/

    // ------------------- FORGOT PASSWORD SCREEN -------------------
    composable(AppRoutes.FORGOT_PASSWORD) {
        ForgotPasswordScreen(
            onBackToLogin = { navController.popBackStack() }
        )
    }
}