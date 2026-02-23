package cat.copernic.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import cat.copernic.mobile.features.vehicles.ui.VehicleListScreen
import cat.copernic.mobile.ui.theme.MobileTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobileTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    VehicleListScreen(
                        onVehicleClick = { vehicleId ->
                            // De momento solo mostramos el ID en consola
                            println("Vehículo seleccionado: $vehicleId")
                            // Aquí luego navegarás al detalle
                        },
                        onBackPressed = {
                            // En la pantalla principal, back sale de la app
                            finish()
                        }
                    )
                }
            }
        }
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