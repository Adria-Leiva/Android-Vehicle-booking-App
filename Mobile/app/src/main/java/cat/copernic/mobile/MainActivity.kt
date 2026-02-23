package cat.copernic.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cat.copernic.mobile.features.vehicles.ui.VehicleDetailScreen
import cat.copernic.mobile.features.vehicles.ui.VehicleListScreen
import cat.copernic.mobile.ui.theme.MobileTheme

// RUTES DE NAVEGACIÓ
object VehicleRoutes {
    const val HOME = "home"
    const val LIST = "vehicle_list"
    const val DETAIL = "vehicle_detail/{vehicleId}"
    fun detailRoute(vehicleId: String) = "vehicle_detail/$vehicleId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobileTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = VehicleRoutes.HOME
    ) {
        // HOME SCREEN (menú principal)
        composable(VehicleRoutes.HOME) {
            HomeScreen(
                onNavigateToVehicles = { navController.navigate(VehicleRoutes.LIST) }
            )
        }

        // VEHICLE LIST SCREEN
        composable(VehicleRoutes.LIST) {
            VehicleListScreen(
                onVehicleClick = { vehicleId ->
                    // Navega al detalle cuando se hace clic en un vehículo
                    navController.navigate(VehicleRoutes.detailRoute(vehicleId))
                },
                onBackPressed = {
                    // Vuelve a la pantalla de inicio
                    navController.popBackStack()
                }
            )
        }

        // VEHICLE DETAIL SCREEN
        composable(VehicleRoutes.DETAIL) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getString("vehicleId") ?: ""
            VehicleDetailScreen(
                vehicleId = vehicleId,
                onBackPressed = {
                    // Vuelve a la lista de vehículos
                    navController.popBackStack()
                }
            )
        }
    }
}

@Composable
fun HomeScreen(
    onNavigateToVehicles: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Benvingut a l'app",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onNavigateToVehicles,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Veure vehicles")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainActivityPreview() {
    MobileTheme {
        AppNavigation()
    }
}


/*package cat.copernic.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import cat.copernic.mobile.features.auth.ui.ForgotPasswordScreen
import cat.copernic.mobile.features.auth.ui.LoginScreen
import cat.copernic.mobile.features.profile.ui.LogoutScreen
import cat.copernic.mobile.features.profile.ui.EditProfileScreen
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import cat.copernic.mobile.model.*
import cat.copernic.mobile.features.reservation.ui.screens.LlistatReservesScreen
import java.math.BigDecimal
import java.time.LocalDate

object AuthRoutes {
    const val LOGIN = "login"
    const val FORGOT_PASSWORD = "forgot_password"
    const val EDIT_PROFILE = "edit_profile"
    const val LOGOUT = "logout"
}
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Datos de prueba (Mocks)
        val llistaDeProba = listOf(
            Reserva(
                idReserva = 51L,
                dataInici = LocalDate.now(),
                dataFi = LocalDate.now().plusDays(5),
                importTotal = BigDecimal("250.00"),
                vehicle = Vehicle(matricula = "1234-ABC", motor = "Híbrid", color = "Blanc")
            ),
            Reserva(
                idReserva = 51L,
                dataInici = LocalDate.now(),
                dataFi = LocalDate.now().plusDays(4),
                importTotal = BigDecimal("250.00"),
                vehicle = Vehicle(matricula = "1234-ABC", motor = "Híbrid", color = "Blanc")
            ),
            Reserva(
                idReserva = 51L,
                dataInici = LocalDate.now(),
                dataFi = LocalDate.now().plusDays(6),
                importTotal = BigDecimal("250.00"),
                vehicle = Vehicle(matricula = "1234-ABC", motor = "Híbrid", color = "Blanc")
            )
        )

        setContent {

            MaterialTheme {
                LlistatReservesScreen(llistaReserves = llistaDeProba)
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LlistatReservesPreview() {

    val reservaPrueba = Reserva(
        idReserva = 123L,
        dataInici = LocalDate.now(),
        dataFi = LocalDate.now().plusDays(4),
        importTotal = BigDecimal("180.50"),
        vehicle = Vehicle(
            matricula = "9999-ABC",
            motor = "Elèctric",
            color = "Vermell"
        )
    )
    val llistaMocada = listOf(reservaPrueba, reservaPrueba.copy(idReserva = 124L))

    MaterialTheme {
        LlistatReservesScreen(llistaReserves = llistaMocada)

    }
}

@Composable
fun AuthNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = AuthRoutes.LOGIN) {

        composable(AuthRoutes.LOGIN) {
            LoginScreen(
                onForgotPassword = { navController.navigate(AuthRoutes.FORGOT_PASSWORD) },
                onLoginSuccess = { navController.navigate(AuthRoutes.EDIT_PROFILE) }
            )
        }

        composable(AuthRoutes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onBackToLogin = { navController.navigate(AuthRoutes.LOGIN) }
            )
        }

        composable(AuthRoutes.EDIT_PROFILE) {
            EditProfileScreen(
                onBack = { navController.navigate(AuthRoutes.LOGOUT) },
                onLogout = { navController.navigate(AuthRoutes.LOGOUT) }
            )
        }

        composable(AuthRoutes.LOGOUT) {
            LogoutScreen(
                onConfirmLogout = { navController.navigate(AuthRoutes.LOGIN) },
                onCancel = { navController.navigate(AuthRoutes.EDIT_PROFILE) }
            )
        }
    }
}
*/