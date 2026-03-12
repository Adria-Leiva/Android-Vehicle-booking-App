package cat.copernic.mobile.core.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import cat.copernic.mobile.core.components.BottomNavigationBar
import cat.copernic.mobile.features.auth.ui.LoginScreen
import cat.copernic.mobile.features.auth.ui.ForgotPasswordScreen
import cat.copernic.mobile.features.auth.ui.LoginViewModel
import cat.copernic.mobile.features.auth.ui.RegisterScreen
import cat.copernic.mobile.features.auth.ui.RegisterViewModel
import cat.copernic.mobile.features.auth.ui.ResetPasswordScreen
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
    registerViewModel: RegisterViewModel,
    editProfileViewModel: EditProfileViewModel, // <-- recibe correctamente
    vehicleViewModel: VehicleViewModel,
    reservaViewModel: ReservaViewModel,
    isLoggedIn: Boolean
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                navController = navController,
                currentRoute = currentRoute,
                isLoggedIn = isLoggedIn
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
            composable("register") {
                RegisterScreen(
                    navController = navController,
                    viewModel = registerViewModel, // Asegúrate de tener este ViewModel creado
                    onBackToLogin = {
                        navController.popBackStack() // Vuelve atrás
                    }
                )
            }

            // ------------------- FORGOT PASSWORD SCREEN -------------------
            composable(AppRoutes.FORGOT_PASSWORD) {
                ForgotPasswordScreen(
                    navController = navController,   // Pasamos navController para navegación interna
                    onBackToLogin = { navController.popBackStack() }
                )
            }


            // ------------------- RESET PASSWORD SCREEN -------------------
            composable(AppRoutes.RESET_PASSWORD) {
                ResetPasswordScreen(
                    onBackToLogin = { navController.navigate(AppRoutes.LOGIN) { popUpTo(0) } }
                )
            }


            // ------------------- LOGOUT SCREEN -------------------

            composable(AppRoutes.LOGOUT) {
                LogoutScreen(
                    viewModel = loginViewModel,
                    onConfirm = { navController.navigate(AppRoutes.LOGIN) { popUpTo(0) } },
                    onCancel = { navController.popBackStack() }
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
                )
            }

            // ------------------- VEHICLE DETAIL SCREEN -------------------
            // Shows detailed information about a specific vehicle
            composable(route = AppRoutes.VEHICLE_DETAIL,
                arguments = listOf(
                    navArgument("id") { type = NavType.StringType },
                    navArgument("start") { type = NavType.StringType },
                    navArgument("end") { type = NavType.StringType }
                )
            )
            { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                val diaStart = backStackEntry.arguments?.getString("start") ?: ""
                val diaEnd = backStackEntry.arguments?.getString("end") ?: ""
                VehicleDetailScreen(
                    vehicleId = id,
                    viewModel = vehicleViewModel,
                    onBackPressed = { navController.popBackStack() },
                    isLoggedIn = isLoggedIn,
                    reservaViewModel = reservaViewModel,
                    onNavigateToLogin = {navController.navigate(AppRoutes.LOGIN)},
                    startDate = diaStart,
                    endDate = diaEnd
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
                    navController = navController,
                    editProfileViewModel = editProfileViewModel,
                    loginViewModel = loginViewModel,
                    onLogoutSuccess = {

                        loginViewModel.logout()
                        //Eliminem les reserves guardades en ram
                        //de l'anterior logged user
                        reservaViewModel.clearData()

                        navController.navigate(AppRoutes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            }
        }

    }

