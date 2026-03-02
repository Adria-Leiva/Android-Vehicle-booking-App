package cat.copernic.mobile.core.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import cat.copernic.mobile.core.navigation.AppRoutes

// ----------------- BOTTOM NAVIGATION BAR -----------------
@Composable
fun BottomNavigationBar(
    navController: NavHostController,
    currentRoute: String?
) {
    NavigationBar {
        NavigationBarItem(
            selected = currentRoute == AppRoutes.VEHICLE_LIST,
            onClick = {
                navController.navigate(AppRoutes.VEHICLE_LIST) {
                    popUpTo(AppRoutes.VEHICLE_LIST) { inclusive = true }
                    launchSingleTop = true
                }
            },
            icon = { Icon(Icons.Default.DirectionsCar, contentDescription = "Vehicles") },
            label = { Text("Vehicles") }
        )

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