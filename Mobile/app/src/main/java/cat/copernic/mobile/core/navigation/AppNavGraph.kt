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
import cat.copernic.mobile.features.profile.ui.EditProfileScreen
import cat.copernic.mobile.main.screens.HomeScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    loginViewModel: LoginViewModel,
    registerViewModel: RegisterViewModel,
    vehicleViewModel: VehicleViewModel
) {
    NavHost(
        navController = navController,
        startDestination = AppRoutes.LOGIN
    ) {
        // ------------- AUTH -------------
        authGraph(navController, loginViewModel, registerViewModel)

        // ------------- HOME -------------
        composable(AppRoutes.HOME) {
            HomeScreen(
                onLogout = {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToVehicles = { navController.navigate(AppRoutes.VEHICLE_LIST) },
                onNavigateToEditProfile = { navController.navigate(AppRoutes.EDIT_PROFILE) }
            )
        }

        // ------------- VEHICLES -------------
        vehiclesGraph(navController, vehicleViewModel)

        // ------------- PROFILE -------------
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

// ------------- FUNCIONES AGRUPADORAS -------------

private fun NavGraphBuilder.authGraph(
    navController: NavHostController,
    loginViewModel: LoginViewModel,
    registerViewModel: RegisterViewModel
) {
    composable(AppRoutes.LOGIN) {
        LoginScreen(
            viewModel = loginViewModel,
            onLoginSuccess = { navController.navigate(AppRoutes.HOME) },
            onForgotPassword = { navController.navigate(AppRoutes.FORGOT_PASSWORD) },
            onRegisterClick = { navController.navigate(AppRoutes.REGISTER) }
        )
    }

    /*composable(AppRoutes.REGISTER) {
        RegisterScreen(
            navController = navController,
            viewModel = registerViewModel,
            onBackToLogin = { navController.popBackStack() }
        )
    }*/

    composable(AppRoutes.FORGOT_PASSWORD) {
        ForgotPasswordScreen(
            onBackToLogin = { navController.popBackStack() }
        )
    }
}

private fun NavGraphBuilder.vehiclesGraph(
    navController: NavHostController,
    viewModel: VehicleViewModel
) {
    composable(AppRoutes.VEHICLE_LIST) {
        VehicleListScreen(
            viewModel = viewModel,
            onVehicleClick = { id -> navController.navigate(AppRoutes.vehicleDetail(id)) },
            onBackPressed = { navController.popBackStack() }
        )
    }

    composable(AppRoutes.VEHICLE_DETAIL) { backStackEntry ->
        val id = backStackEntry.arguments?.getString("id") ?: ""
        VehicleDetailScreen(
            vehicleId = id,
            viewModel = viewModel,
            onBackPressed = { navController.popBackStack() }
        )
    }
}