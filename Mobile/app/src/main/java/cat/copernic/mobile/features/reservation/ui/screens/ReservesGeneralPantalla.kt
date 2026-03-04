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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import cat.copernic.mobile.features.reservation.ui.ReservaUiState
import cat.copernic.mobile.features.reservation.ui.ReservaViewModel
import cat.copernic.mobile.model.Vehicle
import java.math.BigDecimal
import java.time.LocalDate
import java.util.Date

// --- LA PANTALLA QUE USA EL VIEWMODEL ---
@Composable
fun LlistatReservesScreen(viewModel: ReservaViewModel = viewModel()) {

    LlistatReservesContent(viewModel.reservesList,viewModel.isLoading)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LlistatReservesContent(
    llistaReserves: List<ReservaUiState>,
    isLoading: Boolean
) {
    var isAscending by remember { mutableStateOf(true) }

    // Ordenamos la lista basándonos en ese estado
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
                    items(
                        items=llistaOrdenada,
                        key = {it.idReserva}
                        ) { itemSate ->
                            ItemReserva(
                                uiState = itemSate,
                                onAnularClick={/*cridar a la funció d'anular del viewmodel*/}
                                )
                    }
                }
            }
        }
    }
}
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LlistatReservesPreview() {
    val hoy = LocalDate.now()

    val datosFalsos = listOf(
        ReservaUiState(
            idReserva = "Reservation #101",
            rangDates = "10/05/2026 ➔ 15/05/2026",
            matricula = "1234-ABC",
            motor = "Motor: Híbrid",
            preuTotal = BigDecimal("100.50"), // Usamos BigDecimal real
            deposit = 50L,                             // Usamos Long
            mostrarBotoAnular = true,
            dataInici = hoy.plusDays(10)               // Una fecha en el futuro
        ),
        ReservaUiState(
            idReserva = "Reservation #102",
            rangDates = "01/01/2024 ➔ 05/01/2024",
            matricula = "5678-DEF",
            motor = "Motor: Dièsel",
            preuTotal = BigDecimal("250.00"),
            deposit = 100L,
            mostrarBotoAnular = false,
            dataInici = hoy.minusMonths(2)             // Una fecha en el pasado
        )
    )

    MaterialTheme {
        LlistatReservesContent(
            llistaReserves = datosFalsos,
            isLoading = false
        )
    }
}
@Composable
fun ItemReserva(
    uiState: ReservaUiState,
    onAnularClick: () -> Unit // Acción que se ejecutará al pulsar
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Cabecera: ID y Fechas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = uiState.idReserva,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = uiState.rangDates,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Información del vehículo
            uiState.matricula?.let { matricula ->
                Text(text = matricula, style = MaterialTheme.typography.titleMedium)
                Text(text = uiState.motor, style = MaterialTheme.typography.bodySmall)
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))

            // Fila inferior: Precios y Botón de Acción
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total: ${uiState.preuTotal}€",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = "Deposit: ${uiState.deposit}",
                        style = MaterialTheme.typography.bodySmall)
                }

                // LÓGICA: El botón solo aparece si el DTO dice que se puede
                if (uiState.mostrarBotoAnular) {
                    OutlinedButton(
                        onClick = onAnularClick,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Vista Previa Tarjeta")
@Composable
fun ItemReservaPreview() {
    // 1. Creamos el estado de interfaz (DTO) con datos "ficticios"
    val hoy = LocalDate.now()

    val uiStateEjemplo = ReservaUiState(
        idReserva = "Reservation #99",
        rangDates = "20/05/2026 ➔ 22/05/2026",
        matricula = "1234-BBB",
        motor = "Motor: Diesel",
        preuTotal = BigDecimal("120.00"),
        deposit = 300L,
        mostrarBotoAnular = true, // Forzamos true para ver cómo queda el botón
        dataInici = hoy.plusDays(5)
    )

    MaterialTheme {
        // 2. Llamamos a la función con el nuevo objeto y una lambda vacía para el click
        ItemReserva(
            uiState = uiStateEjemplo,
            onAnularClick = { /* No hace nada en la preview */ }
        )
    }
}