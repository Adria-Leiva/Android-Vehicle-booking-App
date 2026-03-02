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
import cat.copernic.mobile.features.vehicles.ui.VehicleDetailScreen
import cat.copernic.mobile.features.vehicles.ui.viewmodel.VehicleViewModel
import cat.copernic.mobile.features.profile.ui.EditProfileScreen

/**
 * ------------------- HOME SCREEN -------------------
 * Main container with bottom navigation.
 * All app screens after login are shown inside this NavHost.
 *
 * @param navController Navigation controller for handling bottom tab navigation
 * @param vehicleViewModel ViewModel for vehicle-related screens
 * @param onLogout Callback function triggered when user logs out
 */
@Composable
fun HomeScreen(
    navController: NavHostController,
    vehicleViewModel: VehicleViewModel,
    //reservaViewModel: ReservaViewModel, //TODO: TEMPORARILY COMMENTED
    onLogout: () -> Unit
) {
    // Get current route to highlight the correct bottom navigation tab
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
        // Internal navigation for the bottom tabs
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
                        // Navigate to vehicle detail with the selected ID
                        navController.navigate(AppRoutes.vehicleDetail(id))
                    },
                    onBackPressed = { navController.popBackStack() }
                )
            }

            // ------------------- VEHICLE DETAIL -------------------
            // Shows detailed information about a specific vehicle
            composable(AppRoutes.VEHICLE_DETAIL) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                VehicleDetailScreen(
                    vehicleId = id,
                    viewModel = vehicleViewModel,
                    onBackPressed = { navController.popBackStack() }
                )
            }

            // ------------------- RESERVATIONS TAB -------------------
            //TODO: TEMPORARILY COMMENTED
            /*composable(AppRoutes.RESERVATIONS) {
                LlistatReservesScreen(viewModel = reservaViewModel)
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