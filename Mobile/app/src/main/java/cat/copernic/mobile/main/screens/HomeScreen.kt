package cat.copernic.mobile.main.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import cat.copernic.mobile.core.components.BottomNavigationBar
import cat.copernic.mobile.core.navigation.AppRoutes
import cat.copernic.mobile.features.vehicles.ui.VehicleListScreen
import cat.copernic.mobile.features.vehicles.ui.viewmodel.VehicleViewModel
import cat.copernic.mobile.features.profile.ui.EditProfileScreen
//import cat.copernic.mobile.features.reservation.ui.ReservationListScreen
//import cat.copernic.mobile.features.reservation.ui.viewmodel.ReservationViewModel

/**
 * ------------------- HOME SCREEN -------------------
 * Main screen with bottom navigation tabs.
 * Hosts the bottom navigation bar and manages the navigation between different sections.
 *
 * @param navController Navigation controller for handling bottom tab navigation
 * @param vehicleViewModel ViewModel for vehicle-related screens
 * @param onLogout Callback function triggered when user logs out
 */
@Composable
fun HomeScreen(
    navController: NavHostController,
    vehicleViewModel: VehicleViewModel,
    //reservationViewModel: ReservationViewModel, // Temporarily commented - will be added later
    onLogout: () -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                navController = navController,
                currentRoute = currentRoute
            )
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.VEHICLE_LIST,
            modifier = Modifier.padding(paddingValues)
        ) {
            // ------------------- VEHICLES TAB -------------------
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

            // ------------------- RESERVATIONS TAB -------------------
            /*composable(AppRoutes.RESERVATIONS) {
                ReservationListScreen(
                    viewModel = reservationViewModel,
                    onCreateReservation = { /* Navigate to create reservation */ },
                    onReservationClick = { id -> /* Navigate to reservation detail */ }
                )
            }*/

            // ------------------- PROFILE TAB -------------------
            // Shows the edit profile screen
            composable(AppRoutes.EDIT_PROFILE) {
                EditProfileScreen(
                    onBack = { navController.popBackStack() },
                    onLogout = onLogout
                )
            }
        }
    }
}