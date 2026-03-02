package cat.copernic.mobile.features.reservation.ui.screens

/*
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import cat.copernic.mobile.model.Vehicle
import java.math.BigDecimal
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LlistatReservesScreen(llistaReserves: List<Reserva>) {
    // 1. Creamos un estado para recordar si el orden es ascendente o descendente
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
                title = { Text("Les meves reserves") },
                // 3. 'actions' coloca elementos a la derecha del título
                actions = {
                    IconButton(onClick = { isAscending = !isAscending }) {
                        Icon(
                            imageVector = if (isAscending) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                            contentDescription = if (isAscending) "Ordre Ascendent" else "Ordre Descendent"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        if (llistaOrdenada.isEmpty()) {
            // Opcional: Mostrar mensaje si no hay reservas
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("No hi ha reserves disponibles")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                items(llistaOrdenada) { reserva ->
                    ItemReserva(reserva = reserva)
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Pantalla Completa de Reserves"
)
@Composable
fun LlistatReservesScreenPreview() {

    val reservesDeProva = listOf(
        Reserva(
            idReserva = 101L,
            dataInici = LocalDate.now(),
            dataFi = LocalDate.now().plusDays(3),
            importTotal = BigDecimal("150.00"),
            vehicle = Vehicle(matricula = "1234-ABC", motor = "Híbrid", nom = "", color = "Negre")
        ),
        Reserva(
            idReserva = 102L,
            dataInici = LocalDate.now().plusDays(5),
            dataFi = LocalDate.now().plusDays(10),
            importTotal = BigDecimal("420.00"),
            vehicle = Vehicle(matricula = "5678-GHT", motor = "Elèctric", nom = "", color = "Negre")
        ),
        // Puc afegir más per provar el scroll del LazyColumn
        Reserva(
            idReserva = 102L,
            dataInici = LocalDate.now().plusDays(5),
            dataFi = LocalDate.now().plusDays(10),
            importTotal = BigDecimal("420.00"),
            vehicle = Vehicle(matricula = "5678-GHT", motor = "Elèctric", nom = "", color = "Negre")
        ),
        Reserva(
            idReserva = 102L,
            dataInici = LocalDate.now().plusDays(5),
            dataFi = LocalDate.now().plusDays(10),
            importTotal = BigDecimal("420.00"),
            vehicle = Vehicle(matricula = "5678-GHT", motor = "Elèctric", nom = "", color = "Negre")
        ),
        Reserva(
            idReserva = 102L,
            dataInici = LocalDate.now().plusDays(5),
            dataFi = LocalDate.now().plusDays(10),
            importTotal = BigDecimal("420.00"),
            vehicle = Vehicle(matricula = "5678-GHT", motor = "Elèctric", nom = "", color = "Negre")
        ),
    )


    MaterialTheme {
        LlistatReservesScreen(llistaReserves = reservesDeProva)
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
                    text = "Reserva #${reserva.idReserva ?: "---"}",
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
                Text(text = "Coche: ${v.matricula}", style = MaterialTheme.typography.titleMedium)
                Text(text = "Motor: ${v.motor} | Color: ${v.color}", style = MaterialTheme.typography.bodySmall)
            }
            Divider(Modifier.padding(vertical = 8.dp))
            Text(
                text = "Total: ${reserva.importTotal} €",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.tertiary
            )
        }
    }
}


@Preview(showBackground = true, name = "Vista Previa Tarjeta")
@Composable
fun ItemReservaPreview() {
    // Creamos un objeto de reserva ficticio para "rellenar" el diseño
    val date: Date = Date()
    val reservaDeEjemplo = Reserva(
        idReserva = 99L,
        dataInici = LocalDate.now(),
        dataFi = LocalDate.now().plusDays(2),
        importTotal = BigDecimal("120.00"),
        vehicle = Vehicle(matricula = "1234-BBB", motor = "Gasoil", nom = "", color = "Negre")
    )

    MaterialTheme {
        // Llamamos a la función pasándole el objeto de ejemplo
        ItemReserva(reserva = reservaDeEjemplo)
    }
}*/