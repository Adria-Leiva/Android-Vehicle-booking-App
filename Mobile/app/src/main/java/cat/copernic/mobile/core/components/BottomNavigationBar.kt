package cat.copernic.mobile.core.components

import android.se.omapi.Session
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import cat.copernic.mobile.core.navigation.AppRoutes
import cat.copernic.mobile.core.session.SessionManager

/**
 * ------------------- BOTTOM NAVIGATION BAR -------------------
 * Bottom navigation component for the main sections of the app.
 * Provides navigation between Vehicles, Reservations (future), and Profile screens.
 *
 * @param navController The navigation controller used to navigate between destinations
 * @param currentRoute The currently active route to determine which tab is selected
 */
@Composable
fun BottomNavigationBar(
    navController: NavHostController,
    currentRoute: String?,
    isLoggedIn: Boolean
) {
    NavigationBar {
        // ------------------- VEHICLES TAB -------------------
        // Navigates to the vehicles list screen
        NavigationBarItem(
            selected = currentRoute == AppRoutes.VEHICLE_LIST ||
                    currentRoute?.startsWith("vehicle/") == true,
            onClick = {
                // Navigate to vehicles list, clearing back stack to avoid stacking
                navController.navigate(AppRoutes.VEHICLE_LIST) {
                    popUpTo(AppRoutes.VEHICLE_LIST) { inclusive = true }
                    launchSingleTop = true
                }
            },
            icon = { Icon(Icons.Default.DirectionsCar, contentDescription = "Vehicles") },
            label = { Text("Vehicles") }
        )

        // ------------------- RESERVATIONS TAB -------------------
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

        // ------------------- PROFILE/LOGIN TAB -------------------
        // Shows Profile if logged in, otherwise shows Login
        NavigationBarItem(
            selected = if (isLoggedIn) {
                currentRoute == AppRoutes.EDIT_PROFILE
            }
            else {
                currentRoute == AppRoutes.LOGIN
            },
            onClick = {
                if (isLoggedIn) {
                    // Navigate to profile
                    navController.navigate(AppRoutes.EDIT_PROFILE) {
                        popUpTo(AppRoutes.EDIT_PROFILE) { inclusive = true }
                        launchSingleTop = true
                    }
                }
                else {
                    // Navigate to login
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            },
            icon = {
                Icon(
                    imageVector = if (isLoggedIn) Icons.Default.Person else Icons.AutoMirrored.Filled.Login,
                    contentDescription = if (isLoggedIn) "Profile" else "Login"
                )
            },
            label = {
                Text(if (isLoggedIn) "Profile" else "Log In")
            }
        )
    }
}