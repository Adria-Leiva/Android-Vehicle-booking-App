package cat.copernic.mobile

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import cat.copernic.mobile.model.*
import cat.copernic.mobile.features.reservation.ui.screens.LlistatReservesScreen
import java.math.BigDecimal
import androidx.navigation.compose.rememberNavController
import java.time.LocalDate
import cat.copernic.mobile.core.navigation.AuthNavGraph

object AuthRoutes {
    const val LOGIN = "login"
    const val FORGOT_PASSWORD = "forgot_password"
    const val EDIT_PROFILE = "edit_profile"
    const val LOGOUT = "logout"
}
class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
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
               // LlistatReservesScreen(llistaReserves = llistaDeProba)
                LlistatReservesScreen()


                /*val navController = rememberNavController()

                AuthNavGraph(navController)*/

            }
        }
    }
}




