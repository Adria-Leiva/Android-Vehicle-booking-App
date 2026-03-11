package cat.copernic.mobile.features.reservation.ui.screens


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cat.copernic.mobile.model.Reserva
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import cat.copernic.mobile.core.session.SessionManager
import cat.copernic.mobile.features.reservation.ui.ReservaViewModel
import cat.copernic.mobile.model.Vehicle
import java.time.LocalDate
import java.util.Date


@Composable
fun LlistatReservesScreen(
    viewModel: ReservaViewModel,
    onNavigateToReservaDetail: (Reserva) -> Unit
) {

    //Obtenim el context actual de la aplicacio
    val context = LocalContext.current

    //Inicialitzem el SessionManager amb remember
    // per evitar perdre-ho al refrescar
    val sessionManager = remember{ SessionManager(context) }

    val emailGuardat = sessionManager.fetchEmail()

    LaunchedEffect(emailGuardat) {
        if (emailGuardat != null) {
            // Llamamos a la función del ViewModel pasando el email recuperado
            viewModel.fetchReservesByEmail()
        } else {
            // Opcional: Aquí podrías redirigir al Login si no hay email
            println("Error: User Not logged")
        }
    }

    LlistatReservesContent(
        llistaReserves = viewModel.reservesList,
        isLoading = viewModel.isLoading,
        onNavigateToReservaDetail = onNavigateToReservaDetail
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LlistatReservesContent(
    llistaReserves: List<Reserva>,
    isLoading: Boolean,
    onNavigateToReservaDetail: (Reserva) -> Unit
) {
    var isAscending by remember { mutableStateOf(true) }

    // 2. Ordenamos la lista basándonos en ese estado
    // Usamos 'dataInici' para la ordenación
    val llistaOrdenada = remember(llistaReserves, isAscending) {
        if (isAscending) {
            llistaReserves.sortedBy { it.dataInici }
        } else {
            llistaReserves.sortedByDescending { it.dataInici }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My reservations") },
                actions = {
                    AssistChip(
                        onClick = { isAscending = !isAscending }, // Cambia el orden al hacer click
                        label = { Text(if (isAscending) "Date" else "Date") }, // Muestra la dirección actual
                        leadingIcon = {
                            Icon(
                                imageVector = if (isAscending) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                                contentDescription = "Sort reservations"
                            )
                        }
                    )
                }
            )
        }
    ) { paddingValues ->
        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            llistaOrdenada.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    Text("No reservations made")
                }
            }
            else -> {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                    items(llistaOrdenada) { reserva ->
                        ItemReserva(
                            reserva = reserva,
                            onViewDetails = {
                                // Naveguem a la pantalla de detall passant la reserva seleccionada
                                onNavigateToReservaDetail(reserva)
                            }
                        )
                    }
                }
            }
        }
    }
}



@Composable
fun ItemReserva(
    reserva: Reserva,
    onViewDetails: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Reservation #${reserva.idReserva ?: "---"}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${reserva.dataInici ?: ""} ➔ ${reserva.dataFi ?: ""}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            reserva.vehicle?.let { v ->
                Text(text = "Car: ${v.matricula}", style = MaterialTheme.typography.titleMedium)
                Text(text = "Motor: ${v.motor} | Color: ${v.color}", style = MaterialTheme.typography.bodySmall)
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))

            Text(
                text = "Total: ${reserva.importTotal} €",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.tertiary
            )
            Text(
                text = "Deposit: ${reserva.fiancaPagada} €",
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Botó per anar a la pantalla de detall de la reserva
            Button(
                onClick = onViewDetails,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(15.dp)
            ) {
                Text("View Details")
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LlistatReservesPreview() {
    // Creamos una lista "Mocada" (falsa) para la vista previa
    val datosFalsos = listOf(
        Reserva(idReserva = 1L, importTotal = 100.0, vehicle = Vehicle(matricula = "1234-ABC",nom="Toyota")),
        Reserva(idReserva = 2L, importTotal = 250.0, vehicle = Vehicle(matricula = "5678-DEF",nom="Skoda"))
    )


    MaterialTheme {
        // Llamamos directamente al contenido pasándole los datos falsos e isLoading = false
        LlistatReservesContent(
            llistaReserves = datosFalsos,
            isLoading = false,
            onNavigateToReservaDetail = {}
        )
    }
}


@Preview(showBackground = true, name = "Vista Previa Tarjeta")
@Composable
fun ItemReservaPreview() {
    // Creamos un objeto de reserva ficticio para "rellenar" el diseño
    val date: Date = Date()
    val reservaDeEjemplo = Reserva(
        idReserva = 99L,
        dataInici = LocalDate.now().toString(),
        dataFi = LocalDate.now().plusDays(2).toString(),
        importTotal = 120.00,
        vehicle = Vehicle(matricula = "1234-BBB", color = "Negre", nom = "BMW")
    )

    MaterialTheme {
        // Llamamos a la función pasándole el objeto de ejemplo
        ItemReserva(
            reserva = reservaDeEjemplo,
            onViewDetails = {}
        )
    }
}