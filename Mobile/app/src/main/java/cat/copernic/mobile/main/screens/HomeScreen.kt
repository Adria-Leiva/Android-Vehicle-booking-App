package cat.copernic.mobile.main.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import cat.copernic.mobile.core.components.BottomNavigationBar
import cat.copernic.mobile.features.reservation.ui.ReservaViewModel
import cat.copernic.mobile.features.vehicles.ui.viewmodel.VehicleViewModel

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
    reservaViewModel: ReservaViewModel,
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
        // This Box is just a visual placeholder
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Text("") // Empty text, no content
        }
    }
}