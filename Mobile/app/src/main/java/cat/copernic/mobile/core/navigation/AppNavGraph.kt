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
 * -@param reservationViewModel ViewModel for reservation screens
 */
@Composable
fun AppNavGraph(
    navController: NavHostController,
    loginViewModel: LoginViewModel,
    registerViewModel: RegisterViewModel,
    vehicleViewModel: VehicleViewModel,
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
                navController = navController,
                vehicleViewModel = vehicleViewModel,
                //reservationViewModel = reservationViewModel,
                onLogout = {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // ------------------- VEHICLES SECTION -------------------
        vehiclesGraph(navController, vehicleViewModel)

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
    loginViewModel: LoginViewModel,
    //registerViewModel: RegisterViewModel
) {
    // ------------------- LOGIN SCREEN -------------------
    // First screen of the authentication flow
    composable(AppRoutes.LOGIN) {
        LoginScreen(
            viewModel = loginViewModel,
            onLoginSuccess = { navController.navigate(AppRoutes.HOME) },
            onForgotPassword = { navController.navigate(AppRoutes.FORGOT_PASSWORD) },
            onRegisterClick = { navController.navigate(AppRoutes.REGISTER) }
        )
    }

    // ------------------- REGISTER SCREEN -------------------
    // Temporarily commented out - will be implemented later
    /*composable(AppRoutes.REGISTER) {
        RegisterScreen(
            navController = navController,
            viewModel = registerViewModel,
            onBackToLogin = { navController.popBackStack() }
        )
    }*/

    // ------------------- FORGOT PASSWORD SCREEN -------------------
    // Password recovery screen
    composable(AppRoutes.FORGOT_PASSWORD) {
        ForgotPasswordScreen(
            onBackToLogin = { navController.popBackStack() }
        )
    }
}

// ------------------- VEHICLES GRAPH -------------------
// Groups all vehicle-related screens
private fun NavGraphBuilder.vehiclesGraph(
    navController: NavHostController,
    viewModel: VehicleViewModel
) {
    // ------------------- VEHICLE LIST SCREEN -------------------
    // Shows a list of all available vehicles
    composable(AppRoutes.VEHICLE_LIST) {
        VehicleListScreen(
            viewModel = viewModel,
            onVehicleClick = { id -> navController.navigate(AppRoutes.vehicleDetail(id)) },
            onBackPressed = { navController.popBackStack() }
        )
    }

    // ------------------- VEHICLE DETAIL SCREEN -------------------
    // Shows detailed information about a specific vehicle
    composable(AppRoutes.VEHICLE_DETAIL) { backStackEntry ->
        val id = backStackEntry.arguments?.getString("id") ?: ""
        VehicleDetailScreen(
            vehicleId = id,
            viewModel = viewModel,
            onBackPressed = { navController.popBackStack() }
        )
    }
}