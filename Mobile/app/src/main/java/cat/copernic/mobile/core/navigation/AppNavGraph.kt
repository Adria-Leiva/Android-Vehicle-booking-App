package cat.copernic.mobile.core.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import cat.copernic.mobile.core.components.BottomNavigationBar
import cat.copernic.mobile.features.auth.ui.LoginScreen
import cat.copernic.mobile.features.auth.ui.ForgotPasswordScreen
import cat.copernic.mobile.features.auth.ui.LoginViewModel
import cat.copernic.mobile.features.auth.ui.RegisterScreen
import cat.copernic.mobile.features.auth.ui.RegisterViewModel
import cat.copernic.mobile.features.vehicles.ui.viewmodel.VehicleViewModel
import cat.copernic.mobile.features.profile.ui.EditProfileScreen
import cat.copernic.mobile.features.profile.ui.EditProfileViewModel
import cat.copernic.mobile.features.profile.ui.LogoutScreen
import cat.copernic.mobile.features.reservation.ui.ReservaViewModel
import cat.copernic.mobile.features.reservation.ui.screens.LlistatReservesScreen
import cat.copernic.mobile.features.vehicles.ui.VehicleDetailScreen
import cat.copernic.mobile.features.vehicles.ui.VehicleListScreen


/**
 * ------------------- APP NAVIGATION GRAPH -------------------
 * Main navigation host that orchestrates all app screens.
 * Receives ViewModels from MainActivity and passes them down to screens.
 *
 * @param navController The navigation controller for this graph
 * @param loginViewModel ViewModel for login screen
 * @param vehicleViewModel ViewModel for vehicle screens
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavGraph(
    navController: NavHostController,
    loginViewModel: LoginViewModel,
    vehicleViewModel: VehicleViewModel,
    reservaViewModel: ReservaViewModel,
    registerViewModel: RegisterViewModel,
    editProfileViewModel: EditProfileViewModel
) {
    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                navController = navController,
                currentRoute = null
            )
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.VEHICLE_LIST,
            modifier = Modifier.padding(paddingValues)
        ) {
            // ------------------- LOGIN SCREEN -------------------
            // First screen of the app. Navigates to VEHICLE_LIST on success
            composable(AppRoutes.LOGIN) {
                LoginScreen(
                    viewModel = loginViewModel,
                    onLoginSuccess = { navController.navigate(AppRoutes.VEHICLE_LIST) },
                    onForgotPassword = { navController.navigate(AppRoutes.FORGOT_PASSWORD) },
                    onRegisterClick = { navController.navigate(AppRoutes.REGISTER) }
                )
            }

            // ------------------- REGISTER SCREEN -------------------
            // Placeholder for future implementation
            composable(AppRoutes.REGISTER) {
                RegisterScreen(
                    navController = navController,
                    viewModel = registerViewModel,
                    onBackToLogin = {
                        navController.navigate(AppRoutes.LOGIN) {
                            popUpTo(AppRoutes.LOGIN) { inclusive = true }
                        }
                    }
                )
            }


            // ------------------- FORGOT PASSWORD SCREEN -------------------
            // Password recovery screen. Returns to LOGIN when finished.
            composable(AppRoutes.FORGOT_PASSWORD) {
                ForgotPasswordScreen(
                    onBackToLogin = { navController.popBackStack() }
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
                    /*onBackPressed = { navController.popBackStack() }*/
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
            //------------------- RESERVATIONS SECTION -------------------
            // Todo: caldra adaptar-ho versio amb email + la nevacio a pantalla de detalls reserva
            // El user accedeix a les seves reserves
            composable (AppRoutes.RESERVATIONS){
                LlistatReservesScreen(
                    viewModel=reservaViewModel,

                    )
            }

            // ------------------- PROFILE SECTION -------------------
            // User profile editing screen. Can be accessed directly or via bottom nav.
            composable(AppRoutes.EDIT_PROFILE) {
                EditProfileScreen(
                    editProfileViewModel,
                    onBack = { navController.popBackStack() },
                    onLogout = {
                        // Navigate back to login and clear entire back stack
                        navController.navigate(AppRoutes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            // AÑADIDO: Ahora usamos registerViewModel aquí
            composable(AppRoutes.REGISTER) {
                RegisterScreen(
                    navController = navController,
                    viewModel = registerViewModel,
                    onBackToLogin = {
                        navController.navigate(AppRoutes.LOGIN) {
                            popUpTo(AppRoutes.LOGIN) { inclusive = true }
                        }
                    }
                )
            }

            // AÑADIDO: Ruta de olvidar contraseña
            composable(AppRoutes.FORGOT_PASSWORD) {
                ForgotPasswordScreen(
                    onBackToLogin = { navController.navigate(AppRoutes.LOGIN) }
                )
            }

            composable(AppRoutes.EDIT_PROFILE) {
                EditProfileScreen(
                    viewModel = editProfileViewModel,
                    onBack = {
                        // Navegamos a la lista y limpiamos la pantalla de edición de la pila
                        navController.navigate(AppRoutes.VEHICLE_LIST) {
                            popUpTo(AppRoutes.EDIT_PROFILE) { inclusive = true }
                        }
                    },
                    onLogout = {
                        navController.navigate(AppRoutes.VEHICLE_LIST) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(AppRoutes.LOGOUT) {
                LogoutScreen(
                    viewModel = loginViewModel,
                    onConfirm = {
                        loginViewModel.logout {
                            navController.navigate(AppRoutes.HOME) {
                                popUpTo(AppRoutes.HOME) { inclusive = true }
                            }
                        }
                    },
                    onCancel = { navController.popBackStack() }
                )
            }
        }
    }

}