package cat.copernic.mobile.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import cat.copernic.mobile.features.auth.ui.LoginScreen
import cat.copernic.mobile.features.auth.ui.ForgotPasswordScreen
import cat.copernic.mobile.features.auth.ui.LoginViewModel
import cat.copernic.mobile.features.vehicles.ui.viewmodel.VehicleViewModel
import cat.copernic.mobile.features.profile.ui.EditProfileScreen
import cat.copernic.mobile.features.reservation.ui.ReservaViewModel
import cat.copernic.mobile.features.vehicles.ui.VehicleDetailScreen
import cat.copernic.mobile.features.vehicles.ui.VehicleListScreen
import cat.copernic.mobile.main.screens.HomeScreen

/**
 * ------------------- APP NAVIGATION GRAPH -------------------
 * Main navigation host that orchestrates all app screens.
 * Receives ViewModels from MainActivity and passes them down to screens.
 *
 * @param navController The navigation controller for this graph
 * @param loginViewModel ViewModel for login screen
 * @param vehicleViewModel ViewModel for vehicle screens
 */
@Composable
fun AppNavGraph(
    navController: NavHostController,
    loginViewModel: LoginViewModel,
    vehicleViewModel: VehicleViewModel,
    reservaViewModel: ReservaViewModel
) {
    NavHost(
        navController = navController,
        startDestination = AppRoutes.LOGIN
    ) {
        // ------------------- LOGIN SCREEN -------------------
        // First screen of the app. Navigates to HOME on success
        composable(AppRoutes.LOGIN) {
            LoginScreen(
                viewModel = loginViewModel,
                onLoginSuccess = { navController.navigate(AppRoutes.HOME) },
                onForgotPassword = { navController.navigate(AppRoutes.FORGOT_PASSWORD) },
                onRegisterClick = { navController.navigate(AppRoutes.REGISTER) }
            )
        }

        // ------------------- REGISTER SCREEN -------------------
        // Placeholder for future implementation
        composable(AppRoutes.REGISTER) {} //TODO: TEMPORARILY COMMENTED

        // ------------------- FORGOT PASSWORD SCREEN -------------------
        // Password recovery screen. Returns to LOGIN when finished.
        composable(AppRoutes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onBackToLogin = { navController.popBackStack() }
            )
        }

        // ------------------- HOME SECTION -------------------
        // Main screen of the app after successful login.
        composable(AppRoutes.HOME) {
            HomeScreen(
                navController = navController,
                vehicleViewModel = vehicleViewModel,
                reservaViewModel = reservaViewModel, 
                onLogout = {
                    // Navigate back to login and clear entire back stack
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // ------------------- VEHICLE LIST SCREEN -------------------
        // Shows the list of available vehicles
        composable(AppRoutes.VEHICLE_LIST) {
            VehicleListScreen(
                viewModel = vehicleViewModel,
                onVehicleClick = { id ->
                    navController.navigate(AppRoutes.vehicleDetail(id))
                },
                onBackPressed = { navController.popBackStack() }
            )
        }

        // ------------------- VEHICLE DETAIL SCREEN -------------------
        // Shows detailed information about a specific vehicle
        composable(AppRoutes.VEHICLE_DETAIL) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            VehicleDetailScreen(
                vehicleId = id,
                viewModel = vehicleViewModel,
                onBackPressed = { navController.popBackStack() }
            )
        }

        // ------------------- PROFILE SECTION -------------------
        // User profile editing screen. Can be accessed directly or via bottom nav.
        composable(AppRoutes.EDIT_PROFILE) {
            EditProfileScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    // Navigate back to login and clear entire back stack
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}