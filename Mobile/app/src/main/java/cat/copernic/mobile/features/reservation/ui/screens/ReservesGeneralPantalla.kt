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
import androidx.lifecycle.viewmodel.compose.viewModel
import cat.copernic.mobile.core.session.SessionManager
import cat.copernic.mobile.features.reservation.ui.ReservaViewModel
import cat.copernic.mobile.model.Vehicle
import java.math.BigDecimal
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date


@Composable
fun LlistatReservesScreen(viewModel: ReservaViewModel) {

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

    LlistatReservesContent(viewModel.reservesList,viewModel.isLoading)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LlistatReservesContent(
    llistaReserves: List<Reserva>,
    isLoading: Boolean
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
                        ItemReserva(reserva = reserva)
                    }
                }
            }
        }
    }
}



@Composable
fun ItemReserva(reserva: Reserva) {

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
                text = "Total: ${reserva.importTotal} € (deposit not included)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.tertiary
            )
            Text(
                text = "Deposit: ${reserva.fiancaPagada} €",
                )
        }
    }
}