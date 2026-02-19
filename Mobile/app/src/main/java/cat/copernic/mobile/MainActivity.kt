package cat.copernic.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import cat.copernic.mobile.model.*
import cat.copernic.mobile.features.reservation.ui.screens.LlistatReservesScreen
import java.math.BigDecimal
import java.time.LocalDate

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
    // 1. Creamos datos de prueba (Mocks) idénticos a los reales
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

    // 2. Envolvemos la pantalla en el tema de tu app
    // Asegúrate de usar el nombre de tu tema (ej. AppAlquilerTheme)
    MaterialTheme {
        LlistatReservesScreen(llistaReserves = llistaMocada)
    }
}