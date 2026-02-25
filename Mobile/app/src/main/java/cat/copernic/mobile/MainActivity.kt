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
import androidx.navigation.compose.rememberNavController
import cat.copernic.mobile.core.navigation.AuthNavGraph
import cat.copernic.mobile.core.network.RetrofitInstance
import cat.copernic.mobile.core.session.SessionManager
import cat.copernic.mobile.features.auth.data.api.AuthApi
import cat.copernic.mobile.features.auth.data.repository.AuthRepositoryImpl
import cat.copernic.mobile.features.auth.ui.LoginViewModel
import cat.copernic.mobile.features.reservation.ui.screens.LlistatReservesScreen
import cat.copernic.mobile.model.Reserva
import cat.copernic.mobile.model.Vehicle
import java.math.BigDecimal
import java.time.LocalDate

class MainActivity : ComponentActivity() {

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Crear sesión
        val sessionManager = SessionManager(this)

        // Usar RetrofitInstance con interceptor
        val retrofit = RetrofitInstance.getRetrofit(sessionManager)

        // Crear repositorio y ViewModel
        val authApi = retrofit.create(AuthApi::class.java)
        val authRepository = AuthRepositoryImpl(authApi)
        val loginViewModel = LoginViewModel(authRepository, sessionManager)

        // Datos de prueba para reservas
        val llistaDeProba = listOf(
            Reserva(
                idReserva = 51L,
                dataInici = LocalDate.now(),
                dataFi = LocalDate.now().plusDays(5),
                importTotal = BigDecimal("250.00"),
                vehicle = Vehicle(matricula = "1234-ABC", motor = "Híbrid", nom = "Toyota Corolla", color = "Blanc")
            ),
            Reserva(
                idReserva = 52L,
                dataInici = LocalDate.now(),
                dataFi = LocalDate.now().plusDays(4),
                importTotal = BigDecimal("200.00"),
                vehicle = Vehicle(matricula = "1234-ABC", motor = "Híbrid", nom = "Peugeot", color = "Blanc")
            )
        )

        setContent {
            MaterialTheme {
                val navController = rememberNavController()

                AuthNavGraph(
                    navController = navController,
                    loginViewModel = loginViewModel
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LlistatReservesPreview() {
    val reservaPrueba = Reserva(
        idReserva = 123L,
        dataInici = LocalDate.now(),
        dataFi = LocalDate.now().plusDays(4),
        importTotal = BigDecimal("180.50"),
        vehicle = Vehicle(matricula = "9999-ABC", motor = "Elèctric", nom = "Opel", color = "Vermell")
    )
    val llistaMocada = listOf(reservaPrueba, reservaPrueba.copy(idReserva = 124L))

    MaterialTheme {
        LlistatReservesScreen(llistaReserves = llistaMocada)
    }
}