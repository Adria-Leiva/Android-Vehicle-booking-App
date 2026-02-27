package cat.copernic.mobile

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cat.copernic.mobile.core.navigation.AuthNavGraph
import cat.copernic.mobile.core.network.RetrofitInstance
import cat.copernic.mobile.core.session.SessionManager
import cat.copernic.mobile.features.auth.data.api.AuthApi
import cat.copernic.mobile.features.auth.data.repository.AuthRepositoryImpl
import cat.copernic.mobile.features.auth.ui.LoginViewModel
import cat.copernic.mobile.features.auth.ui.RegisterViewModel
import cat.copernic.mobile.core.network.RetrofitInstance
import cat.copernic.mobile.features.reservation.ui.screens.LlistatReservesScreen
import cat.copernic.mobile.model.Reserva
import cat.copernic.mobile.model.Vehicle
import java.math.BigDecimal
import java.time.LocalDate
import cat.copernic.mobile.features.vehicles.ui.VehicleDetailScreen
import cat.copernic.mobile.features.vehicles.ui.VehicleListScreen

// Rutes per a la navegació
object AppRoutes {
    const val HOME = "home"
    const val VEHICLE_LIST = "vehicle_list"
    const val VEHICLE_DETAIL = "vehicle_detail/{vehicleId}"
    const val AUTH_GRAPH = "auth_graph"

    fun vehicleDetail(vehicleId: String) = "vehicle_detail/$vehicleId"
}

class MainActivity : ComponentActivity() {

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Crear API de Retrofit
        val authApi = RetrofitInstance.getRetrofit().create(AuthApi::class.java)

        // Repositorio que se comunica con la API
        val authRepository = AuthRepositoryImpl(authApi)

        // ViewModels
        val loginViewModel = LoginViewModel(authRepository)
        val registerViewModel = RegisterViewModel(authRepository)

        setContent {
            MaterialTheme {
                val navController = rememberNavController()

                // Grafo de navegación de Auth
                AuthNavGraph(
                    navController = navController,
                    loginViewModel = loginViewModel,
                    registerViewModel = registerViewModel
                )
                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.HOME
                ) {
                    // Pantalla d'inici amb botons
                    composable(AppRoutes.HOME) {
                        HomeScreen(
                            onNavigateToVehicles = {
                                navController.navigate(AppRoutes.VEHICLE_LIST)
                            },
                            onNavigateToAuth = {
                                navController.navigate(AppRoutes.AUTH_GRAPH)
                            }
                        )
                    }

                    // Pantalla de llista de vehicles
                    composable(AppRoutes.VEHICLE_LIST) {
                        VehicleListScreen(
                            onVehicleClick = { vehicleId ->
                                // Navega al detall amb l'ID del vehicle
                                navController.navigate(AppRoutes.vehicleDetail(vehicleId))
                            },
                            onBackPressed = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // Pantalla de detall de vehicle
                    composable(AppRoutes.VEHICLE_DETAIL) { backStackEntry ->
                        val vehicleId = backStackEntry.arguments?.getString("vehicleId") ?: ""
                        VehicleDetailScreen(
                            vehicleId = vehicleId,
                            onBackPressed = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // Pantalles d'autenticació
                    composable(AppRoutes.AUTH_GRAPH) {
                        AuthNavGraph(
                            navController = navController,
                            loginViewModel = loginViewModel
                        )
                    }
                }
            }
        }
    }
}

/**
 * Pantalla d'inici amb botons de navegació
 */
@Composable
fun HomeScreen(
    onNavigateToVehicles: () -> Unit,
    onNavigateToAuth: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Botó per anar a vehicles
        Button(
            onClick = onNavigateToVehicles,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = "Vehicles",
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Botó per anar a autenticació
        Button(
            onClick = onNavigateToAuth,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = "Autenticació",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}