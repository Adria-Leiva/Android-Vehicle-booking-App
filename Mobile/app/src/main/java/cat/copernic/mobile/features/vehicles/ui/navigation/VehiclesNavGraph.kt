package cat.copernic.mobile.features.vehicles.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import cat.copernic.mobile.features.vehicles.ui.VehicleDetailScreen
import cat.copernic.mobile.features.vehicles.ui.VehicleListScreen
import cat.copernic.mobile.features.vehicles.ui.viewmodel.VehicleViewModel

// ----------------- VEHICLES ROUTES -----------------
object VehiclesRoutes {
    const val LIST = "vehicles_list"
    const val DETAIL = "vehicles_detail/{vehicleId}"

    fun detailRoute(vehicleId: String) = "vehicles_detail/$vehicleId"
}

@Composable
fun VehiclesNavGraph(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = VehiclesRoutes.LIST
    ) {
        // ----------------- VEHICLE LIST -----------------
        composable(VehiclesRoutes.LIST) {
            val viewModel: VehicleViewModel = viewModel()
            VehicleListScreen(
                viewModel = viewModel,
                onVehicleClick = { vehicleId ->
                    navController.navigate(VehiclesRoutes.detailRoute(vehicleId))
                },
                onBackPressed = { navController.popBackStack() }
            )
        }

        // ----------------- VEHICLE DETAIL -----------------
        composable(VehiclesRoutes.DETAIL) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getString("vehicleId") ?: ""
            val viewModel: VehicleViewModel = viewModel()
            VehicleDetailScreen(
                vehicleId = vehicleId,
                viewModel = viewModel,
                onBackPressed = { navController.popBackStack() }
            )
        }
    }
}