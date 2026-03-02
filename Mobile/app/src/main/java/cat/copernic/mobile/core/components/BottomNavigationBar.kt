package cat.copernic.mobile.core.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import cat.copernic.mobile.core.navigation.AppRoutes

/**
 * ------------------- BOTTOM NAVIGATION BAR -------------------
 * Bottom navigation component for the main sections of the app.
 * Provides navigation between Vehicles, Reservations, and Profile screens.
 *
 * @param navController The navigation controller used to navigate between destinations
 * @param currentRoute The currently active route to determine which tab is selected
 */
@Composable
fun BottomNavigationBar(
    navController: NavHostController,
    currentRoute: String?
) {
    NavigationBar {
        // ------------------- VEHICLES TAB -------------------
        // Navigates to the vehicles list screen
        NavigationBarItem(
            selected = currentRoute == AppRoutes.VEHICLE_LIST,
            onClick = {
                navController.navigate(AppRoutes.VEHICLE_LIST) {
                    // Clear back stack up to this destination to avoid stacking
                    popUpTo(AppRoutes.VEHICLE_LIST) { inclusive = true }
                    // Prevent multiple copies of the same destination
                    launchSingleTop = true
                }
            },
            icon = { Icon(Icons.Default.DirectionsCar, contentDescription = "Vehicles") },
            label = { Text("Vehicles") }
        )

        // ------------------- RESERVATIONS TAB -------------------
        // Navigates to the reservations screen
        NavigationBarItem(
            selected = currentRoute == AppRoutes.RESERVATIONS,
            onClick = {
                navController.navigate(AppRoutes.RESERVATIONS) {
                    popUpTo(AppRoutes.RESERVATIONS) { inclusive = true }
                    launchSingleTop = true
                }
            },
            icon = { Icon(Icons.Default.CalendarToday, contentDescription = "Reservations") },
            label = { Text("Reservations") }
        )

        // ------------------- PROFILE TAB -------------------
        // Navigates to the edit profile screen
        NavigationBarItem(
            selected = currentRoute == AppRoutes.EDIT_PROFILE,
            onClick = {
                navController.navigate(AppRoutes.EDIT_PROFILE) {
                    popUpTo(AppRoutes.EDIT_PROFILE) { inclusive = true }
                    launchSingleTop = true
                }
            },
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile") }
        )
    }
}