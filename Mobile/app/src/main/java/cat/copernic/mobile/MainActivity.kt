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
        vehicle = Vehicle(matricula = "9999-ABC", motor = "Elèctric", color = "Vermell")
    )
    val llistaMocada = listOf(reservaPrueba, reservaPrueba.copy(idReserva = 124L))

    MaterialTheme {
        LlistatReservesScreen(llistaReserves = llistaMocada)
    }
}