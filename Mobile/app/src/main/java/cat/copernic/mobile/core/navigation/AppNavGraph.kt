package cat.copernic.mobile.core.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import cat.copernic.mobile.core.components.BottomNavigationBar
import cat.copernic.mobile.core.network.RetrofitInstance
import cat.copernic.mobile.core.session.SessionManager
import cat.copernic.mobile.features.auth.ui.LoginScreen
import cat.copernic.mobile.features.auth.ui.ForgotPasswordScreen
import cat.copernic.mobile.features.auth.ui.LoginViewModel
import cat.copernic.mobile.features.auth.ui.RegisterScreen
import cat.copernic.mobile.features.auth.ui.RegisterViewModel
import cat.copernic.mobile.features.vehicles.ui.viewmodel.VehicleViewModel
import cat.copernic.mobile.features.profile.ui.EditProfileScreen
import cat.copernic.mobile.features.profile.ui.EditProfileViewModel
import cat.copernic.mobile.features.profile.ui.LogoutScreen
import cat.copernic.mobile.features.reservation.api.ReservaApiService
import cat.copernic.mobile.features.reservation.data.ReservaRepository
import cat.copernic.mobile.features.reservation.ui.ReservaViewModel
import cat.copernic.mobile.features.reservation.ui.screens.LlistatReservesScreen
import cat.copernic.mobile.features.reservation.ui.screens.ReservesDetallPantalla
import cat.copernic.mobile.features.vehicles.ui.VehicleDetailScreen
import cat.copernic.mobile.features.vehicles.ui.VehicleListScreen
import cat.copernic.mobile.model.Reserva


/**
 * ------------------- APP NAVIGATION GRAPH -------------------
 * Graf principal de navegació de l'aplicació.
 * Rep els ViewModels des de MainActivity i els passa a les pantalles corresponents.
 *
 * @param navController Controlador de navegació de l'aplicació
 * @param loginViewModel ViewModel de la pantalla de login
 * @param vehicleViewModel ViewModel de vehicles
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavGraph(
    navController: NavHostController,
    loginViewModel: LoginViewModel,
    registerViewModel: RegisterViewModel,
    editProfileViewModel: EditProfileViewModel, // <-- es rep correctament
    vehicleViewModel: VehicleViewModel,
    reservaViewModel: ReservaViewModel,
    isLoggedIn: Boolean
) {

    // Variable temporal per guardar la reserva seleccionada
    var selectedReserva by remember { mutableStateOf<Reserva?>(null) }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                navController = navController,
                currentRoute = null,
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
            // Primera pantalla de l'aplicació. Navega a VEHICLE_LIST si el login és correcte
            composable(AppRoutes.LOGIN) {
                LoginScreen(
                    viewModel = loginViewModel,
                    onLoginSuccess = { navController.navigate(AppRoutes.VEHICLE_LIST) },
                    onForgotPassword = { navController.navigate(AppRoutes.FORGOT_PASSWORD) },
                    onRegisterClick = { navController.navigate(AppRoutes.REGISTER) }
                )
            }

            // ------------------- REGISTER SCREEN -------------------
            // Pantalla de registre d'usuaris
            composable("register") {
                RegisterScreen(
                    navController = navController,
                    viewModel = registerViewModel,
                    onBackToLogin = {
                        navController.popBackStack() // Torna enrere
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

            // ------------------- LOGOUT SCREEN -------------------
            // Pantalla de confirmació de tancament de sessió
            composable(AppRoutes.LOGOUT) {
                LogoutScreen(
                    viewModel = loginViewModel,
                    onConfirm = { navController.navigate(AppRoutes.LOGIN) { popUpTo(0) } },
                    onCancel = { navController.popBackStack() }
                )
            }

            // ------------------- VEHICLE LIST SCREEN -------------------
            // Mostra el llistat de vehicles disponibles
            composable(AppRoutes.VEHICLE_LIST) {
                VehicleListScreen(
                    viewModel = vehicleViewModel,
                    onVehicleClick = { id ->
                        navController.navigate(AppRoutes.vehicleDetail(id))
                    },
                )
            }

            // ------------------- VEHICLE DETAIL SCREEN -------------------
            // Mostra el detall d'un vehicle concret
            composable(AppRoutes.VEHICLE_DETAIL) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                VehicleDetailScreen(
                    vehicleId = id,
                    viewModel = vehicleViewModel,
                    onBackPressed = { navController.popBackStack() }
                )
            }

            // ------------------- RESERVATIONS SECTION -------------------
            // El client accedeix al llistat de les seves reserves
            composable(AppRoutes.RESERVATIONS) {
                LlistatReservesScreen(
                    viewModel = reservaViewModel,
                    onNavigateToReservaDetail = { reserva ->
                        // Guardem la reserva seleccionada abans de navegar
                        selectedReserva = reserva

                        // Naveguem a la pantalla de detall de reserva
                        navController.navigate(AppRoutes.RESERVATION_DETAIL)
                    }
                )
            }

            // ------------------- RESERVATION DETAIL SCREEN -------------------
            composable(AppRoutes.RESERVATION_DETAIL) {
                val context = LocalContext.current

                // Agafem el sessionManager de RetrofitInstance
                val session = remember { RetrofitInstance.sessionManager }

                // Agafem el reservaService directament
                val api = remember { RetrofitInstance.reservaService }

                // Creem el repository amb els dos paràmetres
                val repository = remember { ReservaRepository(api, session) }

                // Creem el ViewModel
                val viewModel = remember { ReservaViewModel(repository) }

                selectedReserva?.let { reserva ->
                    ReservesDetallPantalla(
                        reserva = reserva,
                        onBackPressed = { navController.popBackStack() },
                        viewModel = viewModel
                    )
                }
            }

            // ------------------- PROFILE SECTION -------------------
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