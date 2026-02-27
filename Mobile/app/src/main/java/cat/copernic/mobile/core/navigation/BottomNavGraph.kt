package cat.copernic.mobile.core.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import cat.copernic.mobile.features.profile.ui.navigation.ProfileNavGraph
//import cat.copernic.mobile.features.reservation.ui.navigation.ReservationNavGraph
import cat.copernic.mobile.features.vehicles.ui.navigation.VehiclesNavGraph

// ----------------- BOTTOM NAVIGATION GRAPH -----------------
@Composable
fun BottomNavGraph(
    navController: NavHostController,
    paddingValues: PaddingValues,
    onLogout: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = AppRoutes.VEHICLES,
        modifier = Modifier.padding(paddingValues)
    ) {
        // ----------------- VEHICLES -----------------
        composable(AppRoutes.VEHICLES) {
            VehiclesNavGraph(
                navController = navController
            )
        }

        // ----------------- RESERVATIONS -----------------
        /*composable(AppRoutes.RESERVATIONS) {
            ReservationNavGraph(
                navController = navController
            )
        }*/

        // ----------------- PROFILE -----------------
        composable(AppRoutes.PROFILE) {
            ProfileNavGraph(
                navController = navController,
                onLogout = onLogout
            )
        }
    }
}